import { useEffect } from 'react';
import { CheckCircle, XCircle, Info, AlertTriangle, X } from 'lucide-react';
import { Toast as ToastType, useToast } from '../contexts/ToastContext';

const toastStyles = {
  success: 'bg-green-50 text-green-800 border-green-200',
  error: 'bg-red-50 text-red-800 border-red-200',
  info: 'bg-blue-50 text-blue-800 border-blue-200',
  warning: 'bg-yellow-50 text-yellow-800 border-yellow-200',
};

const iconStyles = {
  success: 'text-green-500',
  error: 'text-red-500',
  info: 'text-blue-500',
  warning: 'text-yellow-500',
};

const icons = {
  success: CheckCircle,
  error: XCircle,
  info: Info,
  warning: AlertTriangle,
};

export const ToastContainer = () => {
  const { toasts } = useToast();

  return (
    <div className="fixed top-4 right-4 z-50 space-y-2">
      {toasts.map((toast) => (
        <ToastItem key={toast.id} toast={toast} />
      ))}
    </div>
  );
};

const ToastItem = ({ toast }: { toast: ToastType }) => {
  const { removeToast } = useToast();
  const Icon = icons[toast.type];

  useEffect(() => {
    const timer = setTimeout(() => {
      removeToast(toast.id);
    }, 4000);

    return () => clearTimeout(timer);
  }, [toast.id, removeToast]);

  return (
    <div
      className={`
        ${toastStyles[toast.type]}
        border rounded-lg shadow-lg p-4 pr-10 min-w-[300px] max-w-md
        animate-slideIn relative
      `}
    >
      <div className="flex items-start gap-3">
        <Icon className={`${iconStyles[toast.type]} flex-shrink-0 mt-0.5`} size={20} />
        <p className="text-sm font-medium flex-1">{toast.message}</p>
        <button
          onClick={() => removeToast(toast.id)}
          className="absolute top-3 right-3 text-current opacity-60 hover:opacity-100 transition"
          aria-label="Close"
        >
          <X size={16} />
        </button>
      </div>
    </div>
  );
};