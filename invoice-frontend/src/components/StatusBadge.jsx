export default function StatusBadge({ value }) {
  const raw = value || 'UNKNOWN';
  const key = raw.toLowerCase().replaceAll('_', '-');
  return <span className={`pill ${key}`}>{raw.replaceAll('_', ' ')}</span>;
}
