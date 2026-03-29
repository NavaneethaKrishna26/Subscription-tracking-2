import { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import SubscriptionCard from '../components/SubscriptionCard';
import SubscriptionForm from '../components/SubscriptionForm';
import ConfirmDialog from '../components/ConfirmDialog';
import { getAll, getActive, getTotal, remove } from '../api/subscriptionService';
import { Plus, CreditCard, Filter, Loader2 } from 'lucide-react';
import toast from 'react-hot-toast';
import { formatCurrency } from '../utils/formatCurrency';

export default function Dashboard() {
  const [subscriptions, setSubscriptions] = useState([]);
  const [totalCost, setTotalCost] = useState(0);
  const [filter, setFilter] = useState('ALL'); // ALL, ACTIVE, EXPIRED
  const [isLoading, setIsLoading] = useState(true);
  
  // Modal states
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingSubscription, setEditingSubscription] = useState(null);
  
  const [deleteConfirmOpen, setDeleteConfirmOpen] = useState(false);
  const [deletingSubscription, setDeletingSubscription] = useState(null);
  const [isDeleting, setIsDeleting] = useState(false);

  const fetchData = async () => {
    setIsLoading(true);
    try {
      let subsResponse;
      if (filter === 'ACTIVE') {
        subsResponse = await getActive();
      } else {
        subsResponse = await getAll();
      }

      let data = subsResponse.data?.data || [];
      if (filter === 'EXPIRED') {
        data = data.filter(sub => sub.status === 'EXPIRED');
      }
      setSubscriptions(data);

      const totalResponse = await getTotal();
      setTotalCost(totalResponse.data?.data || 0);
    } catch (error) {
      toast.error('Failed to load subscriptions');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [filter]);

  const handleEdit = (sub) => {
    setEditingSubscription(sub);
    setIsFormOpen(true);
  };

  const handleCreate = () => {
    setEditingSubscription(null);
    setIsFormOpen(true);
  };

  const handleDeleteClick = (sub) => {
    setDeletingSubscription(sub);
    setDeleteConfirmOpen(true);
  };

  const handleConfirmDelete = async () => {
    if (!deletingSubscription) return;
    setIsDeleting(true);
    try {
      await remove(deletingSubscription.id);
      toast.success('Subscription deleted');
      setDeleteConfirmOpen(false);
      setDeletingSubscription(null);
      fetchData();
    } catch (error) {
      toast.error('Failed to delete subscription');
    } finally {
      setIsDeleting(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50/50">
      <Navbar />
      
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header & Total Card */}
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-6 mb-8">
          <div>
            <h1 className="text-3xl font-bold text-gray-900 tracking-tight">Your Subscriptions</h1>
            <p className="mt-2 text-sm text-gray-500">Manage and track your recurring expenses</p>
          </div>

          <div className="flex items-center gap-4 bg-white p-4 rounded-2xl shadow-sm border border-blue-100">
            <div className="bg-blue-50 p-3 rounded-xl text-blue-600">
              <CreditCard size={24} />
            </div>
            <div>
              <p className="text-sm font-medium text-gray-500">Monthly Expense</p>
              <p className="text-2xl font-bold text-gray-900">
                {formatCurrency(totalCost)}
                <span className="text-sm font-normal text-gray-500">/mo</span>
              </p>
            </div>
          </div>
        </div>

        {/* Controls */}
        <div className="flex flex-col sm:flex-row items-center justify-between gap-4 mb-8">
          <div className="inline-flex items-center p-1 bg-gray-100/80 rounded-xl space-x-1 w-full sm:w-auto">
            {['ALL', 'ACTIVE', 'EXPIRED'].map(f => (
              <button
                key={f}
                onClick={() => setFilter(f)}
                className={`flex-1 sm:flex-none px-4 py-2 text-sm font-medium rounded-lg transition-all ${
                  filter === f
                    ? 'bg-white text-gray-900 shadow-sm'
                    : 'text-gray-500 hover:text-gray-700 hover:bg-gray-200/50'
                }`}
              >
                {f.charAt(0) + f.slice(1).toLowerCase()}
              </button>
            ))}
          </div>

          <button
            onClick={handleCreate}
            className="w-full sm:w-auto inline-flex items-center justify-center gap-2 rounded-xl bg-blue-600 px-5 py-2.5 text-sm font-medium text-white shadow-sm shadow-blue-500/30 hover:bg-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 transition-all active:scale-95"
          >
            <Plus size={18} />
            New Subscription
          </button>
        </div>

        {/* Content */}
        {isLoading ? (
          <div className="flex justify-center items-center py-20">
            <Loader2 className="animate-spin text-blue-500" size={32} />
          </div>
        ) : subscriptions.length === 0 ? (
          <div className="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-200">
            <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-gray-50 mb-4">
              <Filter className="text-gray-400" size={28} />
            </div>
            <h3 className="text-lg font-medium text-gray-900">No subscriptions found</h3>
            <p className="mt-1 text-sm text-gray-500">
              {filter === 'ALL' 
                ? "You haven't added any subscriptions yet."
                : `No ${filter.toLowerCase()} subscriptions matching your criteria.`}
            </p>
            {filter === 'ALL' && (
              <button
                onClick={handleCreate}
                className="mt-6 inline-flex items-center gap-2 text-sm font-medium text-blue-600 hover:text-blue-500"
              >
                <Plus size={16} />
                Add your first subscription
              </button>
            )}
          </div>
        ) : (
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
            {subscriptions.map((sub) => (
              <SubscriptionCard
                key={sub.id}
                subscription={sub}
                onEdit={handleEdit}
                onDelete={handleDeleteClick}
              />
            ))}
          </div>
        )}
      </main>

      {/* Modals */}
      {isFormOpen && (
        <SubscriptionForm
          isOpen={isFormOpen}
          onClose={() => setIsFormOpen(false)}
          subscriptionToEdit={editingSubscription}
          onSuccess={fetchData}
        />
      )}

      {deleteConfirmOpen && (
        <ConfirmDialog
          isOpen={deleteConfirmOpen}
          title="Delete Subscription"
          message={`Are you sure you want to delete ${deletingSubscription?.name}? This action cannot be undone.`}
          onConfirm={handleConfirmDelete}
          onCancel={() => setDeleteConfirmOpen(false)}
          isDeleting={isDeleting}
        />
      )}
    </div>
  );
}
