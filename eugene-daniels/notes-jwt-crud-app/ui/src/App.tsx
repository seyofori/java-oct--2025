import { useState } from 'react';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import { ToastProvider } from './contexts/ToastContext';
import { ToastContainer } from './components/Toast';
import { Login } from './components/Login';
import { Signup } from './components/Signup';
import { Notes } from './components/Notes';

const AppContent = () => {
  const { isAuthenticated } = useAuth();
  const [showSignup, setShowSignup] = useState(false);

  if (isAuthenticated) {
    return <Notes />;
  }

  if (showSignup) {
    return (
      <Signup
        onSwitchToLogin={() => setShowSignup(false)}
        onSuccess={() => setShowSignup(false)}
      />
    );
  }

  return <Login onSwitchToSignup={() => setShowSignup(true)} />;
};

function App() {
  return (
    <ToastProvider>
      <AuthProvider>
        <AppContent />
        <ToastContainer />
      </AuthProvider>
    </ToastProvider>
  );
}

export default App;
