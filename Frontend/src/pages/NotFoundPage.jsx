import { Link } from 'react-router-dom';
import { Home } from 'lucide-react';

export default function NotFoundPage() {
  return (
    <div className="min-h-screen bg-gray-50 flex flex-col items-center justify-center px-4">
      <div className="text-center">
        <h1 className="text-9xl font-black text-gray-200">404</h1>
        <h2 className="text-2xl font-bold tracking-tight text-gray-900 sm:text-4xl mt-4">
          Page not found
        </h2>
        <p className="mt-4 text-gray-500 max-w-md mx-auto">
          Sorry, we couldn’t find the page you’re looking for. It might have been moved or doesn't exist.
        </p>
        <div className="mt-10">
          <Link
            to="/dashboard"
            className="inline-flex items-center gap-2 rounded-xl bg-blue-600 px-5 py-3 text-sm font-semibold text-white shadow-lg shadow-blue-500/30 hover:bg-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 transition-all"
          >
            <Home size={18} />
            Back to Dashboard
          </Link>
        </div>
      </div>
    </div>
  );
}
