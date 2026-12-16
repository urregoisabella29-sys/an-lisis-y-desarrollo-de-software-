import { createRoot } from "react-dom/client";

const adminStats = [
  {
    label: "Clientes",
    value: "clientsCount",
    note: "Registrados en la plataforma",
    icon: "users"
  },
  {
    label: "Técnicos",
    value: "techniciansCount",
    note: "Perfiles técnicos registrados",
    icon: "tools"
  },
  {
    label: "Ascensores",
    value: "elevatorsCount",
    note: "Equipos registrados",
    icon: "elevator"
  },
  {
    label: "Mantenimientos",
    value: "maintenanceCount",
    note: "Registros históricos disponibles",
    icon: "calendar"
  },
  {
    label: "Pendientes",
    value: null,
    note: "El modelo actual no guarda el estado de atención.",
    icon: "info",
    unavailable: true
  }
];

const linksByRole = {
  ADMINISTRADOR: [
    { title: "Usuarios", description: "Administrar accesos y perfiles", path: "/admin/usuarios", icon: "users" },
    { title: "Técnicos", description: "Consultar disponibilidad y equipo", path: "/admin/tecnicos", icon: "tools" },
    { title: "Clientes", description: "Ver y gestionar cuentas", path: "/admin/clientes", icon: "user" },
    { title: "Ascensores", description: "Consultar equipos registrados", path: "/admin/ascensores", icon: "elevator" },
    { title: "Mantenimientos", description: "Revisar los registros de servicio", path: "/admin/mantenimientos", icon: "calendar" },
    { title: "Repuestos", description: "Consultar inventario registrado", path: "/admin/repuestos", icon: "box" }
  ],
  TECNICO: [
    { title: "Mis mantenimientos", description: "Consultar y registrar servicios", path: "/tecnico/mantenimientos", icon: "calendar" },
    { title: "Ascensores asignados", description: "Consultar equipos vinculados", path: "/tecnico/ascensores", icon: "elevator" }
  ],
  ASESOR_COMERCIAL: [
    { title: "Clientes y ascensores", description: "Consultar el portafolio registrado", path: "/asesor/clientes", icon: "building" }
  ],
  CLIENTE: [
    { title: "Mis equipos", description: "Ver ascensores y mantenimientos asociados", path: "/cliente/ascensores", icon: "elevator" }
  ]
};

function Icon({ name, contextPath, className = "icon" }) {
  return (
    <svg className={className} aria-hidden="true">
      <use href={`${contextPath}/assets/icons.svg#icon-${name}`} />
    </svg>
  );
}

function StatCard({ stat, root, contextPath }) {
  return (
    <article className={`stat-card${stat.unavailable ? " is-unavailable" : ""}`}>
      <div className="stat-card-top">
        <span className="stat-card-label">{stat.label}</span>
        <span className="stat-icon">
          <Icon name={stat.icon} contextPath={contextPath} />
        </span>
      </div>
      <strong className="stat-card-value">
        {stat.value ? root.dataset[stat.value] : "—"}
      </strong>
      <span className="stat-card-note">{stat.note}</span>
    </article>
  );
}

function QuickLink({ link, contextPath }) {
  return (
    <a className="quick-card" href={`${contextPath}${link.path}`}>
      <span className="quick-card-icon">
        <Icon name={link.icon} contextPath={contextPath} />
      </span>
      <span className="quick-card-copy">
        <strong>{link.title}</strong>
        <span>{link.description}</span>
      </span>
      <Icon name="arrow-right" contextPath={contextPath} className="icon quick-card-arrow" />
    </a>
  );
}

function Dashboard({ root }) {
  const { role, contextPath } = root.dataset;
  const quickLinks = linksByRole[role] ?? [];

  return (
    <>
      {role === "ADMINISTRADOR" && (
        <section aria-labelledby="stats-title">
          <div className="section-heading">
            <h2 id="stats-title">Resumen de la operación</h2>
            <p>Datos actuales de los registros del sistema</p>
          </div>
          <div className="stats-grid">
            {adminStats.map((stat) => (
              <StatCard key={stat.label} stat={stat} root={root} contextPath={contextPath} />
            ))}
          </div>
        </section>
      )}
      <section aria-labelledby="quick-title">
        <div className="section-heading">
          <h2 id="quick-title">Accesos rápidos</h2>
          <p>Módulos disponibles para tu perfil</p>
        </div>
        <div className="quick-grid">
          {quickLinks.map((link) => (
            <QuickLink key={link.path} link={link} contextPath={contextPath} />
          ))}
        </div>
      </section>
    </>
  );
}

const dashboardRoot = document.getElementById("react-dashboard");

if (dashboardRoot) {
  createRoot(dashboardRoot).render(<Dashboard root={dashboardRoot} />);
}
