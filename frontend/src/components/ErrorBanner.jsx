export default function ErrorBanner({ error }) {
  if (!error) return null;
  return (
    <div className="error-banner" role="alert">
      <strong>Something went wrong</strong>
      <p>{error.message}</p>
    </div>
  );
}
