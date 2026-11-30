document.querySelectorAll('.story-term').forEach(function (term) {
    term.addEventListener('click', function (event) {
        if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;

        const glossaryEntry = document.getElementById(term.hash.slice(1));
        const translation = glossaryEntry?.querySelector('.word-translation');
        const definition = term.closest('.story-paragraph').querySelector('.term-definition');
        if (!translation) return;

        event.preventDefault();
        const wasOpen = definition.dataset.term === term.hash;
        definition.dataset.term = wasOpen ? '' : term.hash;
        definition.textContent = wasOpen ? '' : term.textContent + ' — ' + translation.textContent;
    });
});
