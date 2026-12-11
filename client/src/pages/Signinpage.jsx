import React, { useState } from 'react';
import { Link, useNavigate } from "react-router-dom";
import { login } from "../services/api";
import "./Auth.css";

function Signinpage() {
    const navigate = useNavigate();
    const [credentials, setCredentials] = useState({ email: '', password: '' });
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setCredentials({ ...credentials, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError('');
        try {
            const response = await login(credentials);
            const { token, id, name, email, role } = response.data;
            const user = { id, name, email, role };
            localStorage.setItem('token', token);
            localStorage.setItem('user', JSON.stringify(user));
            localStorage.setItem('userRole', role.toLowerCase());

            if (role.toLowerCase() === 'admin') {
                navigate('/admin-dashboard');
            } else if (role.toLowerCase() === 'partner') {
                navigate('/list-car');
            } else {
                navigate('/');
            }
        } catch (err) {
            setError(err.response?.data?.message || 'Invalid email or password');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-box">
                <h2>Welcome Back</h2>
                <p style={{ color: 'rgba(255,255,255,0.6)', marginBottom: '2rem' }}>
                    Please sign in to your AutoDrive account
                </p>

                <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                    <input
                        type="email"
                        name="email"
                        placeholder="Email Address"
                        value={credentials.email}
                        onChange={handleChange}
                        required
                        style={{ padding: '12px', borderRadius: '8px', border: '1px solid #333', background: '#111', color: '#fff' }}
                    />
                    <input
                        type="password"
                        name="password"
                        placeholder="Password"
                        value={credentials.password}
                        onChange={handleChange}
                        required
                        style={{ padding: '12px', borderRadius: '8px', border: '1px solid #333', background: '#111', color: '#fff' }}
                    />

                    {error && <p style={{ color: '#ff4d4d', fontSize: '0.9rem' }}>{error}</p>}

                    <button
                        type="submit"
                        disabled={loading}
                        style={{ 
                            padding: '15px', 
                            borderRadius: '10px', 
                            border: 'none', 
                            background: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', 
                            color: '#000', 
                            fontWeight: '700', 
                            cursor: 'pointer', 
                            textTransform: 'uppercase',
                            marginTop: '1rem'
                        }}
                    >
                        {loading ? 'Signing in...' : 'Sign In'}
                    </button>
                </form>

                <p style={{ marginTop: '2.5rem' }}>
                    New here? <Link to="/signup">Create account</Link>
                </p>
            </div>
        </div>
    );
}

export default Signinpage;
