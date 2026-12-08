(() => {
  const root = document.documentElement;
  const storedTheme = localStorage.getItem("inkwell-theme");
  if (storedTheme === "light" || storedTheme === "dark") {
    if (storedTheme === "light") root.dataset.theme = "light";
    else delete root.dataset.theme;
  }

  document.querySelectorAll("[data-theme-toggle]").forEach((button) => {
    const updateButton = () => {
      const light = root.dataset.theme === "light";
      button.setAttribute("aria-pressed", String(light));
      button.setAttribute("aria-label", `Switch to ${light ? "dark" : "light"} theme`);
      button.title = `Switch to ${light ? "dark" : "light"} theme`;
      button.textContent = light ? "☾" : "☼";
    };
    updateButton();
    button.addEventListener("click", () => {
      const light = root.dataset.theme !== "light";
      if (light) root.dataset.theme = "light";
      else delete root.dataset.theme;
      localStorage.setItem("inkwell-theme", light ? "light" : "dark");
      updateButton();
    });
  });

  const editor = document.querySelector("#content");
  const preview = document.querySelector("[data-preview]");
  if (editor && preview) {
    const updatePreview = () => { preview.textContent = editor.value; };
    editor.addEventListener("input", updatePreview);
    updatePreview();
  }

  document.querySelectorAll("form[data-confirm]").forEach((form) => {
    form.addEventListener("submit", (event) => {
      if (!window.confirm(form.dataset.confirm)) event.preventDefault();
    });
  });
})();
