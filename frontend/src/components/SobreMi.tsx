const FRASE = '¡Hola! Soy Melissa, y estoy feliz de que estés aquí. Soy apasionada del cuidado facial y creé Mely Faciales con el propósito de ayudar a cada persona a sentirse bien con su piel. Mi trabajo consiste en cuidar, limpiar y renovar tu rostro con tratamientos profesionales y personalizados, para que luzcas una piel limpia, brillante y renovada. Cada sesión es un espacio pensado para ti, donde la confianza, el cuidado y la relajación son lo más importante. Porque cuando tu piel se siente bien, tú también brillas.';
const DIRECCION = 'Santa Cruz del Norte, Mayabeque';
// sustituir por la ruta de la foto real de Mely cuando la aporte
const FOTO_SOBRE_MI = '';

export function SobreMi() {
  return (
    <section className="section section-soft" id="sobre-mi" aria-labelledby="sobre-mi-titulo">
      <div className="section-heading">
        <p className="eyebrow">Quién te atiende</p>
        <h2 id="sobre-mi-titulo">Sobre mí</h2>
      </div>
      <div className="sobre-mi-card">
        <div className="sobre-mi-marca" aria-hidden="true">
          {FOTO_SOBRE_MI ? (
            <img className="sobre-mi-marca-foto" src={FOTO_SOBRE_MI} alt="Mely" />
          ) : (
            <>
              <span className="sobre-mi-marca-icono">M</span>
              <span className="sobre-mi-marca-flor">✦</span>
            </>
          )}
        </div>
        <div>
          <p className="sobre-mi-frase">{FRASE}</p>
          <p className="sobre-mi-direccion">{DIRECCION}</p>
        </div>
      </div>
    </section>
  );
}
