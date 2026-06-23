# UI & Visual QA Test Specification: Ollama Web Portal

**Document ID:** `UI_SPEC_OLLAMA_2026_V1`  
**Target Domain:** `https://ollama.com`  
**Scope:** Visual styling, DOM states, layout integrity, responsiveness, and accessibility attributes.

---

## 1. Global Header & Navigation (`UI_NAV`)

### `UI_NAV_01`: Sticky Header Behavior & Scroll Shadow
* **Pre-condition:** Browser viewport width set to `1440px` (Desktop).
* **Step 1:** Load `https://ollama.com`.
* **Step 2:** Observe the top `<header>` element at scroll position `Y: 0`.
* **Step 3:** Scroll down `150px`.
* **Expected UI Result:** * At `Y: 0`, the header background must be fully transparent (`rgba(0,0,0,0)` or equivalent).
  * Upon scrolling past `Y: 50`, the header must remain fixed to the top (`position: sticky` or `fixed`).
  * A subtle lower border or drop-shadow (`box-shadow`) must transition in smoothly to separate the navigation bar from the underlying flowing text.

### `UI_NAV_02`: Interactive Hover States on Navigation Links
* **Step 1:** Hover the mouse pointer over the **"GitHub"**, **"Discord"**, and **"Sign In"** links.
* **Expected UI Result:**
  * Cursor must change to `pointer`.
  * Text color must transition instantly to a higher contrast shade or apply an underline offset.
  * There must be zero layout shift (neighboring elements must not get pushed aside during the hover state).

---

## 2. Hero Section & CTA Rendering (`UI_HERO`)

### `UI_HERO_01`: Primary CTA Button Styling & Alignment
* **Step 1:** Inspect the main **"Download"** CTA button on the home landing page.
* **Expected UI Result:**
  * Button background must render in high-contrast dark/black on light mode (or inverted on dark mode).
  * Border-radius must render cleanly without clipping the inner text nodes.
  * The OS icon (macOS/Windows/Linux logo) positioned inside the CTA button must align vertically centered with the text label (`align-items: center`).

### `UI_HERO_02`: Code Block Syntax Box & Copy Button
* **Step 1:** Locate the terminal preview box below the hero section (`ollama run llama3.2` or equivalent).
* **Step 2:** Hover over the code snippet container.
* **Step 3:** Click the **"Copy"** clipboard icon in the top-right corner of the code block.
* **Expected UI Result:**
  * On hover, the clipboard icon opacity must increase from muted to `1.0`.
  * On click, the clipboard icon must visually toggle to a **Checkmark** (`✓`) icon.
  * A temporary visual confirmation (e.g., tooltip displaying *"Copied!"*) must appear for `1500ms` before smoothly fading out.

---

## 3. Model Catalog & Filter UI (`UI_CATALOG`)

### `UI_CATALOG_01`: Search Bar Focus & Input Sanitization States
* **Pre-condition:** Navigate to `https://ollama.com/library`.
* **Step 1:** Click inside the search input `input[type="search"]`.
* **Step 2:** Type a long string exceeding 50 characters.
* **Expected UI Result:**
  * A distinct focus ring (e.g., `outline: 2px solid`) must highlight the input container.
  * The text must remain constrained within the padding of the input box, horizontal scrolling must enable smoothly, and text must not overflow or overlap the internal search