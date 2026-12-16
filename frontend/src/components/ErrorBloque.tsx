interface Props {
  mensaje: string;
  onReintentar: () => void;
}

export function ErrorBloque({ mensaje, onReintentar }: Props) {
  return (
    <div className="error-box" role="alert">
      <p>{mensaje}</p>
      <button type="button" className="btn btn-outline btn-small" onClick={onReintentar}>Reintentar</button>
    </div>
  );
}
