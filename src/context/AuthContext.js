import React, { createContext, useContext, useState, useEffect } from 'react';

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [userObj, setUserObj] = useState(null); // The full object
  const [userString, setUserString] = useState(""); // For rendering as string when needed
  const [userRole, setUserRole] = useState(null);
  const [token, setToken] = useState(null);

  useEffect(() => {
    const storedUser = localStorage.getItem('user');
    const storedRole = localStorage.getItem('userRole');
    const storedToken = localStorage.getItem('token');
    if (storedUser && storedRole) {
      try {
        const obj = JSON.parse(storedUser);
        setUserObj(obj); // Object for features
        setUserString(obj.email); // String for rendering
      } catch {
        setUserObj(null);
        setUserString("");
      }
      setUserRole(storedRole);
      setToken(storedToken);
    }
  }, []);

  const login = async (email, password) => {
    try {
      let role;
      let id;
      if (email === 'admin@sc.com' && password === '123') {
        id = 1; role = 'Admin';
      } else if (email === 'user@sc.com' && password === '123') {
        id = 2; role = 'User';
      } else if (email === 'operations@sc.com' && password === '123') {
        id = 3; role = 'Operations';
      } else {
        throw new Error('Invalid credentials');
      }
      const userObj = { id, email, role };
      setUserObj(userObj);
      setUserString(email);
      setUserRole(role);
      localStorage.setItem('user', JSON.stringify(userObj));
      localStorage.setItem('userRole', role);
    } catch (error) {
      console.error('Login error:', error);
      throw error;
    }
  };

  const logout = () => {
    setUserObj(null);
    setUserString("");
    setUserRole(null);
    setToken(null);
    localStorage.removeItem('user');
    localStorage.removeItem('userRole');
    localStorage.removeItem('token');
  };

  const value = {
    user: userString,           // For rendering in components
    userObj,                   // For features needing id/email/role
    userRole,
    login,
    logout,
    isAuthenticated: !!userObj,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
