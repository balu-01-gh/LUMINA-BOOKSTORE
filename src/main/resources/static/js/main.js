function showToast(message) {
    const toast = document.createElement('div');
    toast.className = 'toast';
    toast.innerHTML = `
        <i class="fas fa-check-circle" style="color: #2ecc71;"></i>
        <span>${message}</span>
    `;
    document.body.appendChild(toast);

    setTimeout(() => toast.classList.add('show'), 100);

    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => toast.remove(), 500);
    }, 3000);
}

// Search Suggestions
const searchInput = document.getElementById('searchInput');
const searchResults = document.getElementById('searchResults');

if (searchInput) {
    let debounceTimer;
    searchInput.addEventListener('input', function () {
        clearTimeout(debounceTimer);
        const query = this.value.trim();

        if (query.length < 2) {
            searchResults.style.display = 'none';
            return;
        }

        debounceTimer = setTimeout(() => {
            fetch(`/api/books/suggestions?q=${encodeURIComponent(query)}`)
                .then(res => res.json())
                .then(data => {
                    if (data.length > 0) {
                        searchResults.innerHTML = data.map(book => `
                            <div class="suggestion-item" onclick="window.location.href='/books/${book.id}'">
                                <span class="suggestion-title">${book.title}</span>
                                <span class="suggestion-author">by ${book.author}</span>
                            </div>
                        `).join('');
                        searchResults.style.display = 'block';
                    } else {
                        searchResults.style.display = 'none';
                    }
                });
        }, 300);
    });

    document.addEventListener('click', function (e) {
        if (!searchInput.contains(e.target) && !searchResults.contains(e.target)) {
            searchResults.style.display = 'none';
        }
    });
}

// Forms
document.addEventListener('submit', function (e) {
    if (e.target.action && e.target.action.includes('/cart/add')) {
        localStorage.setItem('cartAdded', 'true');
    }

    if (e.target.id === 'checkout-form') {
        e.preventDefault();
        const overlay = document.getElementById('payment-overlay');
        overlay.style.display = 'flex';

        setTimeout(() => {
            e.target.submit();
        }, 3000);
    }
});

window.addEventListener('load', function () {
    if (localStorage.getItem('cartAdded') === 'true') {
        showToast('Item added to your cart!');
        localStorage.removeItem('cartAdded');
    }
});
