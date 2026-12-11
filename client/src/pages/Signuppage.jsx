import React, { useState } from 'react';
import { Link, useNavigate } from "react-router-dom";
import { register } from "../services/api";
import "./Auth.css";

function Signuppage() {
    const navigate = useNavigate();
    const [formData, setFormData] = useState({
        name: "",
        email: "",
        password: "",
        phone: "",
        role: "customer",
    });
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value,
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError('');
        try {
            await register(formData);
            navigate('/signin');
        } catch (err) {
            setError(err.response?.data?.message || 'Registration failed. Try again.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-box">
                <h2>Create Account</h2>
                <p style={{ color: 'rgba(255,255,255,0.6)', marginBottom: '2rem' }}>
                    Join AutoDrive and start your journey
                </p>

                <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                    <input
                        type="text"
                        name="name"
                        placeholder="Full Name"
                        value={formData.name}
                        onChange={handleChange}
                        required
                        style={{ padding: '12px', borderRadius: '8px', border: '1px solid #333', background: '#111', color: '#fff' }}
                    />
                    <input
                        type="email"
                        name="email"
                        placeholder="Email Address"
                        value={formData.email}
                        onChange={handleChange}
                        required
                        style={{ padding: '12px', borderRadius: '8px', border: '1px solid #333', background: '#111', color: '#fff' }}
                    />
                    <input
                        type="tel"
                        name="phone"
                        placeholder="Phone Number"
                        value={formData.phone}
                        onChange={handleChange}
                        required
                        style={{ padding: '12px', borderRadius: '8px', border: '1px solid #333', background: '#111', color: '#fff' }}
                    />
                    <input
                        type="password"
                        name="password"
                        placeholder="Password"
                        value={formData.password}
                        onChange={handleChange}
                        required
                        style={{ padding: '12px', borderRadius: '8px', border: '1px solid #333', background: '#111', color: '#fff' }}
                    />
                    <select
                        name="role"
                        value={formData.role}
                        onChange={handleChange}
                        style={{ padding: '12px', borderRadius: '8px', border: '1px solid #333', background: '#111', color: '#fff' }}
                    >
                        <option value="customer">Customer</option>
                        <option value="partner">Car Owner (Partner)</option>
                    </select>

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
                        {loading ? 'Creating Account...' : 'Sign Up'}
                    </button>
                </form>

                <p style={{ marginTop: '2.5rem' }}>
                    Already have an account? <Link to="/signin">Login</Link>
                </p>
            </div>
        </div>
    );
}

export default Signuppage;
