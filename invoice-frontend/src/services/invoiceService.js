import axios from 'axios';

const API_ROOT = (import.meta.env.VITE_API_URL || 'http://localhost:8052/api').replace(/\/$/, '');
const api = axios.create({ baseURL: API_ROOT, timeout: 60000 });

export const getStats = async () => (await api.get('/dashboard/stats')).data;
export const getInvoices = async () => (await api.get('/invoices')).data;
export const getInvoice = async id => (await api.get(`/invoices/${id}`)).data;
export const uploadInvoice = async file => {
  const body = new FormData(); body.append('file', file);
  return (await api.post('/invoices/upload', body)).data;
};
export const extractInvoice = async id => (await api.post(`/invoices/${id}/extract`)).data;
export const updateInvoice = async (id, data) => (await api.put(`/invoices/${id}`, data)).data;
export const verifyInvoice = async id => (await api.post(`/invoices/${id}/verify`)).data;
export const approveInvoice = async id => (await api.post(`/invoices/${id}/approve`)).data;
export const rejectInvoice = async id => (await api.post(`/invoices/${id}/reject`)).data;
export const fileUrl = id => `${API_ROOT}/invoices/${id}/file`;
export const errorMessage = error => {
  const data = error?.response?.data;
  if (typeof data === 'string') return data;
  return data?.message || data?.error || error?.message || 'Something went wrong. Please try again.';
};
