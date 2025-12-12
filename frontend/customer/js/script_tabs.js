export function initTabs(onTabChanged) {
    const tabs = document.querySelectorAll(".tabs li");
    const contents = document.querySelectorAll(".tab-content");

    tabs.forEach(tab => {
        tab.addEventListener("click", async () => {
            tabs.forEach(t => t.classList.remove("active"));
            contents.forEach(c => c.classList.remove("active"));

            tab.classList.add("active");
            const target = tab.dataset.tab;
            document.getElementById(target)?.classList.add("active");

            await onTabChanged?.(target);
        });
    });
}