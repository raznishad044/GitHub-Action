// Shared authentication utilities
const AuthUtils = {
    async checkAuthStatus() {
        try {
            const response = await fetch('/auth/signin', {
                method: 'GET',
                credentials: 'include'
            });
            return response.ok;
        } catch (error) {
            console.error('Auth check failed:', error);
            return false;
        }
    },

    async login(email, password) {
        try {
            const response = await fetch('/auth/signin', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ email, password }),
                credentials: 'include'
            });

            const data = await response.json();
            return {
                success: response.ok,
                message: data.message || 'Invalid email or password'
            };
        } catch (error) {
            return {
                success: false,
                message: 'Login failed. Please try again.'
            };
        }
    },

    async logout() {
        try {
            await fetch('/auth/signout', {
                method: 'POST',
                credentials: 'include'
            });
            return true;
        } catch (error) {
            console.error('Logout failed:', error);
            return false;
        }
    }
};

export default AuthUtils;