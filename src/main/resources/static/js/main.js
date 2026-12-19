// Общий объект для работы с авторизацией
const SkyBook = {
    // Проверка, авторизован ли пользователь (пример с localStorage)
    isAuthenticated: () => {
        return localStorage.getItem('authToken') !== null || document.cookie.includes('authenticated=true');
    },

    // Обновление навигации (показать/скрыть ссылки)
    updateNavigation: () => {
        const userNav = document.getElementById('userNav');
        if (!userNav) return;

        if (SkyBook.isAuthenticated()) {
            userNav.innerHTML = `
                <li><a href="/bookings/my-bookings">Мои бронирования</a></li>
                <li><a href="#" onclick="SkyBook.logout()">Выйти</a></li>
            `;
        } else {
            userNav.innerHTML = `
                <li><a href="/auth/login">Войти</a></li>
                <li><a href="/auth/register">Регистрация</a></li>
            `;
        }
    },

    // Выход
    logout: () => {
        localStorage.removeItem('authToken');
        document.cookie = 'authenticated=; expires=Thu, 01 Jan 1970 00:00:00 GMT';
        alert('Вы вышли из аккаунта');
        window.location.href = '/';
    },

    // Универсальный fetch с токеном (если нужно)
    authFetch: async (url, options = {}) => {
        const token = localStorage.getItem('authToken');
        const headers = {
            'Content-Type': 'application/json',
            ...(token && { 'Authorization': `Bearer ${token}` })
        };
        return fetch(url, { ...options, headers });
    }
};

// Обновляем навигацию при загрузке любой страницы
document.addEventListener('DOMContentLoaded', SkyBook.updateNavigation);