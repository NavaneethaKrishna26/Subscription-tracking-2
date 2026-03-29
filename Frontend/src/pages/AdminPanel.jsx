import { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import ConfirmDialog from '../components/ConfirmDialog';
import { getUsers, promoteUser, demoteUser } from '../api/adminService';
import { getUsername } from '../utils/auth';
import {
  Users,
  ShieldAlert,
  ShieldCheck,
  ShieldHalf,
  Loader2
} from 'lucide-react';
import toast from 'react-hot-toast';

export default function AdminPanel() {
  const [users, setUsers] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [selectedUser, setSelectedUser] = useState(null);
  const [actionType, setActionType] = useState(''); // 'PROMOTE' | 'DEMOTE'
  const [isProcessing, setIsProcessing] = useState(false);

  const currentUser = getUsername();

  const fetchUsers = async () => {
    setIsLoading(true);
    try {
      const response = await getUsers();
      setUsers(response.data?.data || response.data || []);
    } catch (error) {
      toast.error('Failed to load users');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const handleActionClick = (user, type) => {
    setSelectedUser(user);
    setActionType(type);
    setConfirmOpen(true);
  };

  const handleConfirm = async () => {
    if (!selectedUser) return;
    setIsProcessing(true);
    try {
      if (actionType === 'PROMOTE') {
        await promoteUser(selectedUser.id);
        toast.success('User promoted to Admin');
      } else if (actionType === 'DEMOTE') {
        await demoteUser(selectedUser.id);
        toast.success('Admin access revoked');
      }
      fetchUsers();
    } catch (error) {
      toast.error('Failed to update user role');
    } finally {
      setIsProcessing(false);
      setConfirmOpen(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50/50">
      <Navbar />
      
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8 flex items-center gap-4">
          <div className="bg-indigo-50 p-3 rounded-2xl text-indigo-600">
            <ShieldHalf size={28} />
          </div>
          <div>
            <h1 className="text-3xl font-bold text-gray-900 tracking-tight">Admin Control Panel</h1>
            <p className="mt-1 text-sm text-gray-500">Manage user roles and system access permissions</p>
          </div>
        </div>

        <div className="bg-white shadow-sm ring-1 ring-gray-100 rounded-3xl overflow-hidden">
          <div className="px-6 py-5 border-b border-gray-100 bg-gray-50/50 flex items-center justify-between">
            <h2 className="text-lg font-semibold text-gray-900 flex items-center gap-2">
              <Users size={20} className="text-gray-400" />
              User Directory
            </h2>
          </div>

          {isLoading ? (
            <div className="flex justify-center py-20">
              <Loader2 className="animate-spin text-indigo-500" size={32} />
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-white">
                  <tr>
                    <th scope="col" className="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">
                      User ID
                    </th>
                    <th scope="col" className="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">
                      Username
                    </th>
                    <th scope="col" className="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">
                      Current Role
                    </th>
                    <th scope="col" className="px-6 py-4 text-right text-xs font-semibold text-gray-500 uppercase tracking-wider">
                      Actions
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-100">
                  {users.map((user) => {
                    const isAdmin = user.role === 'ROLE_ADMIN' || user.roles?.includes('ROLE_ADMIN');
                    const isSelf = user.username === currentUser;

                    return (
                      <tr key={user.id} className="hover:bg-gray-50/50 transition-colors">
                        <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                          #{user.id}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          <div className="flex items-center gap-2">
                            <span className="text-sm font-semibold text-gray-700">{user.username}</span>
                            {isSelf && (
                              <span className="inline-flex items-center rounded-md bg-blue-50 px-2 py-1 text-xs font-medium text-blue-700 ring-1 ring-inset ring-blue-700/10">
                                You
                              </span>
                            )}
                          </div>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          {isAdmin ? (
                            <span className="inline-flex items-center gap-1.5 rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700 ring-1 ring-inset ring-indigo-600/20">
                              <ShieldCheck size={14} />
                              Admin
                            </span>
                          ) : (
                            <span className="inline-flex items-center gap-1.5 rounded-full bg-gray-50 px-3 py-1 text-xs font-semibold text-gray-600 ring-1 ring-inset ring-gray-500/20">
                              <Users size={14} />
                              User
                            </span>
                          )}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                          {isAdmin ? (
                            <button
                              disabled={isSelf}
                              onClick={() => handleActionClick(user, 'DEMOTE')}
                              className="inline-flex items-center gap-1.5 text-sm rounded-lg px-3 py-1.5 font-semibold text-red-600 hover:bg-red-50 hover:text-red-700 transition-colors disabled:opacity-30 disabled:hover:bg-transparent"
                            >
                              <ShieldAlert size={16} />
                              Remove Admin
                            </button>
                          ) : (
                            <button
                              onClick={() => handleActionClick(user, 'PROMOTE')}
                              className="inline-flex items-center gap-1.5 text-sm rounded-lg px-3 py-1.5 font-semibold text-indigo-600 hover:bg-indigo-50 hover:text-indigo-700 transition-colors"
                            >
                              <ShieldCheck size={16} />
                              Make Admin
                            </button>
                          )}
                        </td>
                      </tr>
                    );
                  })}
                  {users.length === 0 && (
                    <tr>
                      <td colSpan={4} className="px-6 py-12 text-center text-sm text-gray-500">
                        No users found
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </main>

      <ConfirmDialog
        isOpen={confirmOpen}
        title={actionType === 'PROMOTE' ? 'Promote User' : 'Revoke Admin Access'}
        message={
          actionType === 'PROMOTE'
            ? `Are you sure you want to grant Administrator privileges to ${selectedUser?.username}?`
            : `Are you sure you want to remove Administrator privileges from ${selectedUser?.username}?`
        }
        onConfirm={handleConfirm}
        onCancel={() => setConfirmOpen(false)}
        isDeleting={isProcessing}
      />
    </div>
  );
}
