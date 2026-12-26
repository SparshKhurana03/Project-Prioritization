export default function ErrorBanner({ error }) {
  if (!error) return null;
  const violations = error.violations ?? [];
  return (
    <div className="error-banner" role="alert">
      <strong>{error.title || 'Something went wrong'}</strong>
      {violations.length > 0 ? (
        <ul>
          {violations.map((v, i) => <li key={i}>{v}</li>)}
        </ul>
      ) : (
        <p>{error.message}</p>
      )}
    </div>
  );
}
