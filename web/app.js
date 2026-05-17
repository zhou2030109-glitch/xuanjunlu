const DB_NAME = "growth-journal-notebook";
const STORE_NAME = "entries";
const DB_VERSION = 1;
const LEGACY_STORAGE_KEY = "growth-journal-local-entries";

const CATEGORY_META = {
  growth: {
    label: "成长",
    note: "把这次成长写清楚，以后翻回来时，会更知道自己是怎么一点点变好的。",
    placeholder: "成长不一定轰轰烈烈，它也可以只是今天比昨天更清醒一点。 ",
  },
  conflict: {
    label: "吵架",
    note: "把情绪落在纸面上，能帮你看见争执背后的感受和边界。",
    placeholder: "争吵不只记录对错，也记录彼此需要被看见的地方。",
  },
  outing: {
    label: "一起出去玩",
    note: "快乐被写下来，就不会只在当天短暂地亮一下。",
    placeholder: "好时刻被留下来，普通的一天也会长出纪念意义。",
  },
  daily: {
    label: "日常",
    note: "很多后来很重要的东西，最开始都只是某个平常日子的细节。",
    placeholder: "把普通日子留住，回头看时，它们会连成你自己的生活纹理。",
  },
};

const MAX_IMAGE_EDGE = 1600;
const IMAGE_QUALITY = 0.84;
const MAX_DOTS = 12;

const entryForm = document.querySelector("#entry-form");
const composePanel = document.querySelector("#compose-panel");
const libraryPanel = document.querySelector("#library-panel");
const openComposeBtn = document.querySelector("#open-compose-btn");
const openLibraryBtn = document.querySelector("#open-library-btn");
const closeComposeBtn = document.querySelector("#close-compose-btn");
const closeLibraryBtn = document.querySelector("#close-library-btn");
const entryIdInput = document.querySelector("#entry-id");
const entryCategoryInputs = Array.from(document.querySelectorAll("input[name='entry-category']"));
const entryDateInput = document.querySelector("#entry-date");
const entryTitleInput = document.querySelector("#entry-title");
const entryContentInput = document.querySelector("#entry-content");
const entryImagesInput = document.querySelector("#entry-images");
const imagePreview = document.querySelector("#image-preview");
const resetBtn = document.querySelector("#reset-btn");
const exportBtn = document.querySelector("#export-btn");
const importInput = document.querySelector("#import-file");
const searchInput = document.querySelector("#search-input");
const filterBar = document.querySelector("#filter-bar");
const entryList = document.querySelector("#entry-list");
const formTitle = document.querySelector("#form-title");
const entryCardTemplate = document.querySelector("#entry-card-template");

const viewerCard = document.querySelector("#viewer-card");
const viewerImageWrap = document.querySelector("#viewer-image-wrap");
const viewerImage = document.querySelector("#viewer-image");
const viewerPlaceholder = document.querySelector("#viewer-placeholder");
const placeholderTitle = document.querySelector("#placeholder-title");
const placeholderCopy = document.querySelector("#placeholder-copy");
const viewerCategory = document.querySelector("#viewer-category");
const viewerDate = document.querySelector("#viewer-date");
const viewerTitle = document.querySelector("#viewer-title");
const viewerText = document.querySelector("#viewer-text");
const viewerPhotoCount = document.querySelector("#viewer-photo-count");
const viewerUpdatedAt = document.querySelector("#viewer-updated-at");
const viewerNote = document.querySelector("#viewer-note");
const pageCounter = document.querySelector("#page-counter");
const prevEntryBtn = document.querySelector("#prev-entry-btn");
const nextEntryBtn = document.querySelector("#next-entry-btn");
const randomEntryBtn = document.querySelector("#random-entry-btn");
const editActiveBtn = document.querySelector("#edit-active-btn");
const deleteActiveBtn = document.querySelector("#delete-active-btn");
const favoriteBtn = document.querySelector("#favorite-btn");
const emptyState = document.querySelector("#empty-state");
const sideTitle = document.querySelector("#side-title");
const sideDate = document.querySelector("#side-date");
const sideSummary = document.querySelector("#side-summary");
const favoriteCount = document.querySelector("#favorite-count");
const entryDots = document.querySelector("#entry-dots");

let db;
let entries = [];
let filteredEntries = [];
let draftImages = [];
let currentFilter = "all";
let activeEntryId = null;

initialize();

async function initialize() {
  entryDateInput.value = todayAsLocalDate();
  db = await openDatabase();
  entries = await getAllEntries();

  if (entries.length === 0) {
    const migratedEntries = await migrateLegacyEntries();

    if (migratedEntries.length > 0) {
      entries = migratedEntries;
    }
  }

  renderImagePreview();
  renderEntries();

  entryForm.addEventListener("submit", handleSubmit);
  openComposeBtn.addEventListener("click", () => openOverlay(composePanel));
  openLibraryBtn.addEventListener("click", () => openOverlay(libraryPanel));
  closeComposeBtn.addEventListener("click", () => closeOverlay(composePanel));
  closeLibraryBtn.addEventListener("click", () => closeOverlay(libraryPanel));
  composePanel.addEventListener("click", handleOverlayBackdrop);
  libraryPanel.addEventListener("click", handleOverlayBackdrop);
  entryImagesInput.addEventListener("change", handleImageSelection);
  resetBtn.addEventListener("click", resetForm);
  exportBtn.addEventListener("click", exportEntries);
  importInput.addEventListener("change", importEntries);
  searchInput.addEventListener("input", renderEntries);
  filterBar.addEventListener("click", handleFilterClick);
  prevEntryBtn.addEventListener("click", () => stepEntry(-1));
  nextEntryBtn.addEventListener("click", () => stepEntry(1));
  randomEntryBtn.addEventListener("click", jumpRandomEntry);
  editActiveBtn.addEventListener("click", editActiveEntry);
  deleteActiveBtn.addEventListener("click", deleteActiveEntry);
  favoriteBtn.addEventListener("click", toggleFavoriteActiveEntry);

  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") {
      closeOverlay(composePanel);
      closeOverlay(libraryPanel);
    }
  });
}

function openDatabase() {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, DB_VERSION);

    request.onupgradeneeded = () => {
      const database = request.result;

      if (!database.objectStoreNames.contains(STORE_NAME)) {
        database.createObjectStore(STORE_NAME, { keyPath: "id" });
      }
    };

    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
}

function getAllEntries() {
  return new Promise((resolve, reject) => {
    const transaction = db.transaction(STORE_NAME, "readonly");
    const store = transaction.objectStore(STORE_NAME);
    const request = store.getAll();

    request.onsuccess = () => resolve(normalizeEntries(request.result || []));
    request.onerror = () => reject(request.error);
  });
}

function putEntry(entry) {
  return new Promise((resolve, reject) => {
    const transaction = db.transaction(STORE_NAME, "readwrite");
    const store = transaction.objectStore(STORE_NAME);
    const request = store.put(entry);

    request.onsuccess = () => resolve();
    request.onerror = () => reject(request.error);
  });
}

function deleteEntryFromDb(entryId) {
  return new Promise((resolve, reject) => {
    const transaction = db.transaction(STORE_NAME, "readwrite");
    const store = transaction.objectStore(STORE_NAME);
    const request = store.delete(entryId);

    request.onsuccess = () => resolve();
    request.onerror = () => reject(request.error);
  });
}

function clearEntriesInDb() {
  return new Promise((resolve, reject) => {
    const transaction = db.transaction(STORE_NAME, "readwrite");
    const store = transaction.objectStore(STORE_NAME);
    const request = store.clear();

    request.onsuccess = () => resolve();
    request.onerror = () => reject(request.error);
  });
}

async function handleSubmit(event) {
  event.preventDefault();

  const existingEntry = entries.find((entry) => entry.id === entryIdInput.value);
  const payload = {
    id: entryIdInput.value || createId(),
    category: getSelectedCategory(),
    date: entryDateInput.value || todayAsLocalDate(),
    title: entryTitleInput.value.trim(),
    content: entryContentInput.value.trim(),
    images: draftImages.map((image) => ({
      id: image.id,
      name: image.name,
      dataUrl: image.dataUrl,
    })),
    favorite: existingEntry?.favorite || false,
    updatedAt: new Date().toISOString(),
  };

  await putEntry(payload);
  entries = upsertEntry(entries, payload);
  activeEntryId = payload.id;
  renderEntries();
  resetForm();
  closeOverlay(composePanel);
}

function handleFilterClick(event) {
  const button = event.target.closest("[data-filter]");

  if (!(button instanceof HTMLElement)) {
    return;
  }

  currentFilter = button.dataset.filter || "all";

  filterBar.querySelectorAll(".filter-chip").forEach((chip) => {
    chip.classList.toggle("is-active", chip === button);
  });

  renderEntries();
}

function handleOverlayBackdrop(event) {
  const target = event.target;

  if (target instanceof HTMLElement && target.classList.contains("overlay-backdrop")) {
    const overlay = target.closest(".overlay");

    if (overlay instanceof HTMLElement) {
      closeOverlay(overlay);
    }
  }
}

async function handleImageSelection(event) {
  const files = Array.from(event.target.files || []);

  if (files.length === 0) {
    return;
  }

  const processedImages = await Promise.all(files.map(prepareImage));
  draftImages = draftImages.concat(processedImages.filter(Boolean));
  renderImagePreview();
  entryImagesInput.value = "";
}

async function prepareImage(file) {
  if (!file.type.startsWith("image/")) {
    return null;
  }

  const dataUrl = await readFileAsDataUrl(file);
  const compressedDataUrl = await compressImage(dataUrl);

  return {
    id: createId(),
    name: file.name,
    dataUrl: compressedDataUrl,
  };
}

function readFileAsDataUrl(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result));
    reader.onerror = () => reject(reader.error);
    reader.readAsDataURL(file);
  });
}

function compressImage(dataUrl) {
  return new Promise((resolve, reject) => {
    const image = new Image();
    image.onload = () => {
      const { width, height } = fitSize(image.width, image.height, MAX_IMAGE_EDGE);
      const canvas = document.createElement("canvas");
      canvas.width = width;
      canvas.height = height;

      const context = canvas.getContext("2d");

      if (!context) {
        resolve(dataUrl);
        return;
      }

      context.drawImage(image, 0, 0, width, height);
      resolve(canvas.toDataURL("image/jpeg", IMAGE_QUALITY));
    };

    image.onerror = () => reject(new Error("Image load failed"));
    image.src = dataUrl;
  });
}

function fitSize(width, height, maxEdge) {
  const largestEdge = Math.max(width, height);

  if (largestEdge <= maxEdge) {
    return { width, height };
  }

  const ratio = maxEdge / largestEdge;
  return {
    width: Math.round(width * ratio),
    height: Math.round(height * ratio),
  };
}

function renderImagePreview() {
  imagePreview.innerHTML = "";

  draftImages.forEach((image) => {
    const wrapper = document.createElement("div");
    wrapper.className = "preview-item";

    const img = document.createElement("img");
    img.src = image.dataUrl;
    img.alt = image.name || "预览图片";

    const removeButton = document.createElement("button");
    removeButton.className = "remove-image-btn";
    removeButton.type = "button";
    removeButton.textContent = "×";
    removeButton.addEventListener("click", () => {
      draftImages = draftImages.filter((item) => item.id !== image.id);
      renderImagePreview();
    });

    wrapper.appendChild(img);
    wrapper.appendChild(removeButton);
    imagePreview.appendChild(wrapper);
  });
}

function renderEntries() {
  const query = searchInput.value.trim().toLowerCase();

  filteredEntries = [...entries]
    .sort(sortEntries)
    .filter((entry) => {
      if (currentFilter === "favorite" && !entry.favorite) {
        return false;
      }

      if (currentFilter !== "all" && currentFilter !== "favorite" && entry.category !== currentFilter) {
        return false;
      }

      if (!query) {
        return true;
      }

      return [entry.title, entry.content, CATEGORY_META[entry.category]?.label || ""]
        .join(" ")
        .toLowerCase()
        .includes(query);
    });

  if (!filteredEntries.some((entry) => entry.id === activeEntryId)) {
    activeEntryId = filteredEntries[0]?.id || null;
  }

  favoriteCount.textContent = `${entries.filter((entry) => entry.favorite).length} 页收藏`;

  renderMainPage();
  renderLibraryList();
}

function renderMainPage() {
  const activeEntry = filteredEntries.find((entry) => entry.id === activeEntryId);
  const hasEntries = Boolean(activeEntry);

  viewerCard.hidden = !hasEntries;
  emptyState.hidden = hasEntries;
  viewerCategory.hidden = !hasEntries;
  pageCounter.hidden = !hasEntries;
  favoriteBtn.hidden = !hasEntries;
  prevEntryBtn.hidden = !hasEntries;
  nextEntryBtn.hidden = !hasEntries;
  randomEntryBtn.hidden = !hasEntries;
  editActiveBtn.hidden = !hasEntries;
  deleteActiveBtn.hidden = !hasEntries;

  entryDots.innerHTML = "";

  if (!hasEntries) {
    sideTitle.textContent = "还没有内容";
    sideDate.textContent = "";
    sideSummary.textContent = "写下第一条记录后，主页会固定显示一页，不会再是长条滚动的感觉。";
    favoriteBtn.classList.remove("is-active");
    return;
  }

  const activeIndex = filteredEntries.findIndex((entry) => entry.id === activeEntryId);
  const entryMeta = CATEGORY_META[activeEntry.category] || CATEGORY_META.daily;
  const photoCount = activeEntry.images?.length || 0;
  const title = activeEntry.title || buildFallbackTitle(activeEntry.content);
  const summary = buildSummary(activeEntry.content);

  viewerCategory.textContent = entryMeta.label;
  pageCounter.textContent = `${activeIndex + 1} / ${filteredEntries.length}`;
  viewerDate.textContent = formatDisplayDate(activeEntry.date);
  viewerTitle.textContent = title;
  viewerText.textContent = activeEntry.content || "这一页还没有正文。";
  viewerPhotoCount.textContent = `${photoCount} 张照片`;
  viewerUpdatedAt.textContent = `更新于 ${formatRelativeStamp(activeEntry.updatedAt)}`;
  viewerNote.textContent = entryMeta.note;
  sideTitle.textContent = title;
  sideDate.textContent = viewerDate.textContent;
  sideSummary.textContent = summary;
  favoriteBtn.classList.toggle("is-active", Boolean(activeEntry.favorite));
  favoriteBtn.textContent = activeEntry.favorite ? "已收藏" : "收藏";

  placeholderTitle.textContent = title;
  placeholderCopy.textContent = entryMeta.placeholder.trim();

  const firstImage = activeEntry.images?.[0];

  if (firstImage) {
    viewerImageWrap.hidden = false;
    viewerPlaceholder.hidden = true;
    viewerImage.src = firstImage.dataUrl;
    viewerImage.alt = firstImage.name || "附图";
  } else {
    viewerImageWrap.hidden = true;
    viewerPlaceholder.hidden = false;
    viewerImage.removeAttribute("src");
  }

  prevEntryBtn.disabled = activeIndex <= 0;
  nextEntryBtn.disabled = activeIndex >= filteredEntries.length - 1;

  renderDots(activeIndex);
}

function renderDots(activeIndex) {
  if (filteredEntries.length === 0) {
    return;
  }

  const dotCount = Math.min(filteredEntries.length, MAX_DOTS);
  const step = Math.max(1, Math.ceil(filteredEntries.length / dotCount));

  for (let index = 0; index < filteredEntries.length; index += step) {
    const dot = document.createElement("button");
    dot.type = "button";
    dot.className = "entry-dot";
    dot.ariaLabel = `跳转到第 ${index + 1} 页`;

    const representedEntry = filteredEntries[index];
    const representsActive =
      representedEntry.id === activeEntryId ||
      (index < activeIndex && activeIndex < Math.min(filteredEntries.length, index + step));

    if (representsActive) {
      dot.classList.add("is-active");
    }

    dot.addEventListener("click", () => {
      activeEntryId = representedEntry.id;
      renderMainPage();
      renderLibraryList();
    });

    entryDots.appendChild(dot);
  }
}

function renderLibraryList() {
  entryList.innerHTML = "";

  if (filteredEntries.length === 0) {
    const empty = document.createElement("div");
    empty.className = "empty-state";
    empty.innerHTML = `
      <span class="empty-mark">NOTHING HERE</span>
      <h3>没有找到匹配内容</h3>
      <p>试试切换分类、搜索关键词，或者写下一页新的记录。</p>
    `;
    entryList.appendChild(empty);
    return;
  }

  filteredEntries.forEach((entry) => {
    const fragment = entryCardTemplate.content.cloneNode(true);
    const root = fragment.querySelector(".library-item");
    const category = fragment.querySelector(".library-item-category");
    const favorite = fragment.querySelector(".library-item-favorite");
    const title = fragment.querySelector(".library-item-title");
    const text = fragment.querySelector(".library-item-text");
    const date = fragment.querySelector(".library-item-date");

    category.textContent = CATEGORY_META[entry.category]?.label || "日常";
    favorite.hidden = !entry.favorite;
    title.textContent = entry.title || buildFallbackTitle(entry.content);
    text.textContent = buildSummary(entry.content) || "这一页还没有正文。";
    date.textContent = formatDisplayDate(entry.date);

    root.addEventListener("click", () => {
      activeEntryId = entry.id;
      renderMainPage();
      closeOverlay(libraryPanel);
    });

    entryList.appendChild(fragment);
  });
}

function stepEntry(direction) {
  if (filteredEntries.length === 0) {
    return;
  }

  const currentIndex = filteredEntries.findIndex((entry) => entry.id === activeEntryId);
  const nextIndex = currentIndex + direction;

  if (nextIndex < 0 || nextIndex >= filteredEntries.length) {
    return;
  }

  activeEntryId = filteredEntries[nextIndex].id;
  renderMainPage();
  renderLibraryList();
}

function jumpRandomEntry() {
  if (filteredEntries.length <= 1) {
    return;
  }

  const availableEntries = filteredEntries.filter((entry) => entry.id !== activeEntryId);
  const nextEntry = availableEntries[Math.floor(Math.random() * availableEntries.length)];

  activeEntryId = nextEntry.id;
  renderMainPage();
  renderLibraryList();
}

function editActiveEntry() {
  const activeEntry = filteredEntries.find((entry) => entry.id === activeEntryId);

  if (!activeEntry) {
    return;
  }

  populateForm(activeEntry);
  openOverlay(composePanel);
}

async function deleteActiveEntry() {
  const activeEntry = filteredEntries.find((entry) => entry.id === activeEntryId);

  if (!activeEntry) {
    return;
  }

  const confirmed = window.confirm("确定删除这一页吗？");

  if (!confirmed) {
    return;
  }

  await deleteEntryFromDb(activeEntry.id);
  entries = entries.filter((entry) => entry.id !== activeEntry.id);
  activeEntryId = null;
  renderEntries();
}

async function toggleFavoriteActiveEntry() {
  const activeEntry = entries.find((entry) => entry.id === activeEntryId);

  if (!activeEntry) {
    return;
  }

  const updatedEntry = {
    ...activeEntry,
    favorite: !activeEntry.favorite,
    updatedAt: new Date().toISOString(),
  };

  await putEntry(updatedEntry);
  entries = upsertEntry(entries, updatedEntry);
  activeEntryId = updatedEntry.id;
  renderEntries();
}

function openOverlay(element) {
  element.hidden = false;
}

function closeOverlay(element) {
  element.hidden = true;
}

function populateForm(entry) {
  entryIdInput.value = entry.id;
  setSelectedCategory(entry.category);
  entryDateInput.value = entry.date;
  entryTitleInput.value = entry.title;
  entryContentInput.value = entry.content;
  draftImages = (entry.images || []).map((image) => ({ ...image }));
  renderImagePreview();
  formTitle.textContent = "修改这一页";
}

function resetForm() {
  entryForm.reset();
  entryIdInput.value = "";
  setSelectedCategory("growth");
  entryDateInput.value = todayAsLocalDate();
  entryTitleInput.value = "";
  entryContentInput.value = "";
  draftImages = [];
  renderImagePreview();
  formTitle.textContent = "写一页新记录";
}

async function exportEntries() {
  const payload = {
    exportedAt: new Date().toISOString(),
    entries,
  };

  const blob = new Blob([JSON.stringify(payload)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = `growth-journal-backup-${todayAsLocalDate()}.json`;
  anchor.click();
  URL.revokeObjectURL(url);
}

async function importEntries(event) {
  const [file] = event.target.files || [];

  if (!file) {
    return;
  }

  try {
    const text = await file.text();
    const parsed = JSON.parse(text);
    const importedEntries = normalizeEntries(Array.isArray(parsed) ? parsed : parsed.entries || []);

    await clearEntriesInDb();

    for (const entry of importedEntries) {
      await putEntry(entry);
    }

    entries = importedEntries;
    activeEntryId = importedEntries[0]?.id || null;
    resetForm();
    renderEntries();
    closeOverlay(libraryPanel);
    window.alert("导入成功。");
  } catch (error) {
    window.alert("导入失败，请选择正确的备份文件。");
  } finally {
    importInput.value = "";
  }
}

function normalizeEntries(rawEntries) {
  return rawEntries.map((entry) => ({
    id: entry.id || createId(),
    category: normalizeCategory(entry.category || entry.type),
    date: entry.date || todayAsLocalDate(),
    title: entry.title || "",
    content: entry.content || entry.notes || "",
    images: normalizeImages(entry.images),
    favorite: Boolean(entry.favorite),
    updatedAt: entry.updatedAt || new Date().toISOString(),
  }));
}

function normalizeImages(images) {
  if (!Array.isArray(images)) {
    return [];
  }

  return images
    .map((image) => ({
      id: image.id || createId(),
      name: image.name || "image",
      dataUrl: image.dataUrl || "",
    }))
    .filter((image) => image.dataUrl.startsWith("data:image/"));
}

async function migrateLegacyEntries() {
  try {
    const raw = localStorage.getItem(LEGACY_STORAGE_KEY);

    if (!raw) {
      return [];
    }

    const parsed = JSON.parse(raw);

    if (!Array.isArray(parsed) || parsed.length === 0) {
      return [];
    }

    const migratedEntries = parsed.map((entry) => ({
      id: entry.id || createId(),
      category: normalizeCategory(entry.type || entry.category),
      date: entry.date || todayAsLocalDate(),
      title: entry.title || "",
      content: buildLegacyContent(entry),
      images: [],
      favorite: false,
      updatedAt: entry.updatedAt || new Date().toISOString(),
    }));

    for (const entry of migratedEntries) {
      await putEntry(entry);
    }

    localStorage.removeItem(LEGACY_STORAGE_KEY);
    return migratedEntries;
  } catch (error) {
    return [];
  }
}

function buildLegacyContent(entry) {
  const pieces = [];

  if (entry.notes) {
    pieces.push(entry.notes);
  }

  Object.values(entry.dynamicData || {})
    .filter(Boolean)
    .forEach((value) => pieces.push(String(value)));

  return pieces.join("\n\n").trim();
}

function normalizeCategory(category) {
  if (CATEGORY_META[category]) {
    return category;
  }

  if (category === "moment") {
    return "outing";
  }

  return "daily";
}

function upsertEntry(list, payload) {
  const next = list.filter((entry) => entry.id !== payload.id);
  next.unshift(payload);
  return next;
}

function getSelectedCategory() {
  return entryCategoryInputs.find((input) => input.checked)?.value || "growth";
}

function setSelectedCategory(category) {
  entryCategoryInputs.forEach((input) => {
    input.checked = input.value === category;
  });
}

function sortEntries(a, b) {
  const dateDifference = new Date(b.date).getTime() - new Date(a.date).getTime();

  if (dateDifference !== 0) {
    return dateDifference;
  }

  return new Date(b.updatedAt).getTime() - new Date(a.updatedAt).getTime();
}

function buildFallbackTitle(content) {
  const text = String(content || "").trim();

  if (!text) {
    return "未命名的一页";
  }

  return text.length > 18 ? `${text.slice(0, 18)}…` : text;
}

function buildSummary(content) {
  const text = String(content || "").replace(/\s+/g, " ").trim();

  if (!text) {
    return "";
  }

  return text.length > 84 ? `${text.slice(0, 84)}…` : text;
}

function formatDisplayDate(dateString) {
  if (!dateString) {
    return "未设日期";
  }

  const [year, month, day] = dateString.split("-");
  return `${year} 年 ${Number(month)} 月 ${Number(day)} 日`;
}

function formatRelativeStamp(dateString) {
  if (!dateString) {
    return "今天";
  }

  const target = new Date(dateString);
  const now = new Date();
  const diff = Math.max(0, now.getTime() - target.getTime());
  const minutes = Math.floor(diff / 60_000);

  if (minutes < 1) {
    return "刚刚";
  }

  if (minutes < 60) {
    return `${minutes} 分钟前`;
  }

  const hours = Math.floor(minutes / 60);

  if (hours < 24) {
    return `${hours} 小时前`;
  }

  const days = Math.floor(hours / 24);
  return `${days} 天前`;
}

function todayAsLocalDate() {
  const now = new Date();
  const offset = now.getTimezoneOffset();
  const localDate = new Date(now.getTime() - offset * 60_000);
  return localDate.toISOString().slice(0, 10);
}

function createId() {
  return crypto.randomUUID();
}
