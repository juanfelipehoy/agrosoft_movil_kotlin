--
-- PostgreSQL database dump
--

\restrict cnWMmcL6MGgo8E8SqYD20Ix3fiPUOSwSTeN2VvfYB51jvS32p3E8q50DvV6FuOt

-- Dumped from database version 16.13 (Debian 16.13-1.pgdg13+1)
-- Dumped by pg_dump version 16.13 (Debian 16.13-1.pgdg13+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: movimientos_insumos_tipo_enum; Type: TYPE; Schema: public; Owner: agrosoft
--

CREATE TYPE public.movimientos_insumos_tipo_enum AS ENUM (
    'entrada',
    'salida',
    'transferencia',
    'ajuste'
);


ALTER TYPE public.movimientos_insumos_tipo_enum OWNER TO agrosoft;

--
-- Name: movimientos_produccion_tipo_enum; Type: TYPE; Schema: public; Owner: agrosoft
--

CREATE TYPE public.movimientos_produccion_tipo_enum AS ENUM (
    'SALIDA_VENTA',
    'ENTRADA_ANULACION',
    'AJUSTE_MANUAL_ENTRADA',
    'AJUSTE_MANUAL_SALIDA'
);


ALTER TYPE public.movimientos_produccion_tipo_enum OWNER TO agrosoft;

--
-- Name: pagos_metodo_enum; Type: TYPE; Schema: public; Owner: agrosoft
--

CREATE TYPE public.pagos_metodo_enum AS ENUM (
    'EFECTIVO',
    'TRANSFERENCIA',
    'TARJETA',
    'CHEQUE',
    'OTRO'
);


ALTER TYPE public.pagos_metodo_enum OWNER TO agrosoft;

--
-- Name: ventas_estado_enum; Type: TYPE; Schema: public; Owner: agrosoft
--

CREATE TYPE public.ventas_estado_enum AS ENUM (
    'ACTIVA',
    'ANULADA'
);


ALTER TYPE public.ventas_estado_enum OWNER TO agrosoft;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: actividad_historial; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.actividad_historial (
    id_actividad_historial integer NOT NULL,
    id_actividad integer NOT NULL,
    accion character varying NOT NULL,
    estado_anterior character varying,
    estado_nuevo character varying,
    id_usuario integer NOT NULL,
    observaciones text,
    fecha_registro timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.actividad_historial OWNER TO agrosoft;

--
-- Name: actividad_historial_id_actividad_historial_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.actividad_historial_id_actividad_historial_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.actividad_historial_id_actividad_historial_seq OWNER TO agrosoft;

--
-- Name: actividad_historial_id_actividad_historial_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.actividad_historial_id_actividad_historial_seq OWNED BY public.actividad_historial.id_actividad_historial;


--
-- Name: actividades; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.actividades (
    id_actividad integer NOT NULL,
    titulo character varying NOT NULL,
    descripcion text,
    tipo_actividad character varying NOT NULL,
    estado character varying DEFAULT 'pendiente'::character varying NOT NULL,
    prioridad character varying DEFAULT 'media'::character varying NOT NULL,
    fecha_programada date,
    fecha_inicio date,
    fecha_fin date,
    id_cultivo_real integer,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.actividades OWNER TO agrosoft;

--
-- Name: actividades_evidencias; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.actividades_evidencias (
    id_actividad_evidencia integer NOT NULL,
    id_actividad integer NOT NULL,
    tipo_evidencia character varying NOT NULL,
    archivo_url character varying NOT NULL,
    descripcion text,
    observaciones character varying,
    fecha_registro timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.actividades_evidencias OWNER TO agrosoft;

--
-- Name: actividades_evidencias_id_actividad_evidencia_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.actividades_evidencias_id_actividad_evidencia_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.actividades_evidencias_id_actividad_evidencia_seq OWNER TO agrosoft;

--
-- Name: actividades_evidencias_id_actividad_evidencia_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.actividades_evidencias_id_actividad_evidencia_seq OWNED BY public.actividades_evidencias.id_actividad_evidencia;


--
-- Name: actividades_herramientas; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.actividades_herramientas (
    id_actividad_herramienta integer NOT NULL,
    id_actividad integer NOT NULL,
    nombre_herramienta character varying NOT NULL,
    cantidad integer DEFAULT 1 NOT NULL,
    unidad_medida character varying,
    estado_uso character varying,
    observaciones text
);


ALTER TABLE public.actividades_herramientas OWNER TO agrosoft;

--
-- Name: actividades_herramientas_id_actividad_herramienta_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.actividades_herramientas_id_actividad_herramienta_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.actividades_herramientas_id_actividad_herramienta_seq OWNER TO agrosoft;

--
-- Name: actividades_herramientas_id_actividad_herramienta_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.actividades_herramientas_id_actividad_herramienta_seq OWNED BY public.actividades_herramientas.id_actividad_herramienta;


--
-- Name: actividades_id_actividad_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.actividades_id_actividad_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.actividades_id_actividad_seq OWNER TO agrosoft;

--
-- Name: actividades_id_actividad_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.actividades_id_actividad_seq OWNED BY public.actividades.id_actividad;


--
-- Name: actividades_insumos_reserva; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.actividades_insumos_reserva (
    id integer NOT NULL,
    "actividadId" integer NOT NULL,
    "insumoId" integer NOT NULL,
    "cantidadReservada" double precision NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


ALTER TABLE public.actividades_insumos_reserva OWNER TO agrosoft;

--
-- Name: actividades_insumos_reserva_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.actividades_insumos_reserva_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.actividades_insumos_reserva_id_seq OWNER TO agrosoft;

--
-- Name: actividades_insumos_reserva_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.actividades_insumos_reserva_id_seq OWNED BY public.actividades_insumos_reserva.id;


--
-- Name: actividades_insumos_uso; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.actividades_insumos_uso (
    id integer NOT NULL,
    "actividadId" integer NOT NULL,
    "insumoId" integer NOT NULL,
    "cantidadUsada" double precision NOT NULL,
    "costoUnitarioUso" double precision NOT NULL,
    "costoTotal" double precision NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


ALTER TABLE public.actividades_insumos_uso OWNER TO agrosoft;

--
-- Name: actividades_insumos_uso_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.actividades_insumos_uso_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.actividades_insumos_uso_id_seq OWNER TO agrosoft;

--
-- Name: actividades_insumos_uso_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.actividades_insumos_uso_id_seq OWNED BY public.actividades_insumos_uso.id;


--
-- Name: actividades_responsables; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.actividades_responsables (
    id_actividad_responsable integer NOT NULL,
    id_actividad integer NOT NULL,
    id_usuario integer NOT NULL,
    rol character varying,
    estado_asignacion character varying DEFAULT 'asignado'::character varying NOT NULL
);


ALTER TABLE public.actividades_responsables OWNER TO agrosoft;

--
-- Name: actividades_responsables_id_actividad_responsable_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.actividades_responsables_id_actividad_responsable_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.actividades_responsables_id_actividad_responsable_seq OWNER TO agrosoft;

--
-- Name: actividades_responsables_id_actividad_responsable_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.actividades_responsables_id_actividad_responsable_seq OWNED BY public.actividades_responsables.id_actividad_responsable;


--
-- Name: actividades_servicios; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.actividades_servicios (
    id_actividad_servicio integer NOT NULL,
    id_actividad integer NOT NULL,
    nombre_servicio character varying NOT NULL,
    descripcion text,
    costo numeric(10,2) DEFAULT '0'::numeric NOT NULL,
    proveedor character varying
);


ALTER TABLE public.actividades_servicios OWNER TO agrosoft;

--
-- Name: actividades_servicios_id_actividad_servicio_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.actividades_servicios_id_actividad_servicio_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.actividades_servicios_id_actividad_servicio_seq OWNER TO agrosoft;

--
-- Name: actividades_servicios_id_actividad_servicio_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.actividades_servicios_id_actividad_servicio_seq OWNED BY public.actividades_servicios.id_actividad_servicio;


--
-- Name: almacenes; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.almacenes (
    id integer NOT NULL,
    nombre character varying(255) NOT NULL,
    descripcion text,
    ubicacion character varying(255) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


ALTER TABLE public.almacenes OWNER TO agrosoft;

--
-- Name: almacenes_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.almacenes_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.almacenes_id_seq OWNER TO agrosoft;

--
-- Name: almacenes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.almacenes_id_seq OWNED BY public.almacenes.id;


--
-- Name: categorias; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.categorias (
    id integer NOT NULL,
    nombre character varying NOT NULL,
    descripcion character varying NOT NULL,
    "tipoInsumo" character varying NOT NULL,
    "createdAt" timestamp without time zone DEFAULT now() NOT NULL,
    "updatedAt" timestamp without time zone DEFAULT now() NOT NULL,
    "deletedAt" timestamp without time zone
);


ALTER TABLE public.categorias OWNER TO agrosoft;

--
-- Name: categorias_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.categorias_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.categorias_id_seq OWNER TO agrosoft;

--
-- Name: categorias_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.categorias_id_seq OWNED BY public.categorias.id;


--
-- Name: clientes; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.clientes (
    id integer NOT NULL,
    nombre character varying NOT NULL,
    identificacion character varying NOT NULL,
    telefono character varying,
    email character varying,
    direccion text,
    notas text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


ALTER TABLE public.clientes OWNER TO agrosoft;

--
-- Name: clientes_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.clientes_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.clientes_id_seq OWNER TO agrosoft;

--
-- Name: clientes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.clientes_id_seq OWNED BY public.clientes.id;


--
-- Name: email_codes; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.email_codes (
    id integer NOT NULL,
    "usuarioId" integer NOT NULL,
    code character varying(6) NOT NULL,
    tipo character varying(20) NOT NULL,
    "expiresAt" timestamp without time zone NOT NULL,
    "usedAt" timestamp without time zone,
    "createdAt" timestamp without time zone DEFAULT now() NOT NULL,
    "updatedAt" timestamp without time zone DEFAULT now() NOT NULL,
    "deletedAt" timestamp without time zone,
    "intentosFallidos" integer DEFAULT 0 NOT NULL
);


ALTER TABLE public.email_codes OWNER TO agrosoft;

--
-- Name: email_codes_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.email_codes_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.email_codes_id_seq OWNER TO agrosoft;

--
-- Name: email_codes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.email_codes_id_seq OWNED BY public.email_codes.id;


--
-- Name: facturas; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.facturas (
    id integer NOT NULL,
    venta_id integer NOT NULL,
    numero character varying NOT NULL,
    prefijo character varying,
    fecha_emision timestamp without time zone NOT NULL,
    vencimiento timestamp without time zone,
    qr_url text,
    pdf_url text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


ALTER TABLE public.facturas OWNER TO agrosoft;

--
-- Name: facturas_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.facturas_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.facturas_id_seq OWNER TO agrosoft;

--
-- Name: facturas_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.facturas_id_seq OWNED BY public.facturas.id;


--
-- Name: insumos; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.insumos (
    id integer NOT NULL,
    descripcion text,
    "unidadUso" character varying NOT NULL,
    "stockUso" double precision DEFAULT '0'::double precision NOT NULL,
    "costoUnitario" numeric(10,2) NOT NULL,
    "almacenId" integer,
    "proveedorId" integer,
    "categoriaId" integer,
    estado character varying NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    nombre character varying(255) NOT NULL
);


ALTER TABLE public.insumos OWNER TO agrosoft;

--
-- Name: insumos_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.insumos_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.insumos_id_seq OWNER TO agrosoft;

--
-- Name: insumos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.insumos_id_seq OWNED BY public.insumos.id;


--
-- Name: lotes_produccion; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.lotes_produccion (
    id integer NOT NULL,
    producto_agro_id integer NOT NULL,
    cultivo_id integer NOT NULL,
    lote_id integer NOT NULL,
    sub_lote_id integer,
    actividad_cosecha_id integer,
    calidad character varying,
    cantidad_kg numeric(12,2) NOT NULL,
    stock_disponible_kg numeric(12,2) NOT NULL,
    costo_unitario_kg numeric(12,2) NOT NULL,
    costo_total numeric(12,2) NOT NULL,
    precio_sugerido_kg numeric(12,2),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


ALTER TABLE public.lotes_produccion OWNER TO agrosoft;

--
-- Name: lotes_produccion_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.lotes_produccion_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.lotes_produccion_id_seq OWNER TO agrosoft;

--
-- Name: lotes_produccion_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.lotes_produccion_id_seq OWNED BY public.lotes_produccion.id;


--
-- Name: movimientos_insumos; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.movimientos_insumos (
    id integer NOT NULL,
    "insumoId" integer NOT NULL,
    tipo public.movimientos_insumos_tipo_enum NOT NULL,
    "cantidadPresentacion" double precision NOT NULL,
    "cantidadUso" double precision NOT NULL,
    "costoUnitarioPresentacion" double precision NOT NULL,
    "costoUnitarioUso" double precision NOT NULL,
    "costoTotal" double precision NOT NULL,
    "valorInventarioResultante" double precision NOT NULL,
    descripcion text,
    "actividadId" integer,
    "usuarioId" integer NOT NULL,
    "almacenOrigenId" integer,
    "almacenDestinoId" integer,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


ALTER TABLE public.movimientos_insumos OWNER TO agrosoft;

--
-- Name: movimientos_insumos_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.movimientos_insumos_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.movimientos_insumos_id_seq OWNER TO agrosoft;

--
-- Name: movimientos_insumos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.movimientos_insumos_id_seq OWNED BY public.movimientos_insumos.id;


--
-- Name: movimientos_produccion; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.movimientos_produccion (
    id integer NOT NULL,
    lote_produccion_id integer NOT NULL,
    tipo public.movimientos_produccion_tipo_enum NOT NULL,
    cantidad_kg numeric(12,2) NOT NULL,
    costo_unitario_kg numeric(12,2) NOT NULL,
    costo_total numeric(12,2) NOT NULL,
    venta_id integer,
    descripcion text,
    usuario_id integer NOT NULL,
    fecha timestamp without time zone NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.movimientos_produccion OWNER TO agrosoft;

--
-- Name: movimientos_produccion_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.movimientos_produccion_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.movimientos_produccion_id_seq OWNER TO agrosoft;

--
-- Name: movimientos_produccion_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.movimientos_produccion_id_seq OWNED BY public.movimientos_produccion.id;


--
-- Name: pagos; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.pagos (
    id integer NOT NULL,
    venta_id integer NOT NULL,
    metodo public.pagos_metodo_enum NOT NULL,
    monto numeric(12,2) NOT NULL,
    moneda character varying(10) NOT NULL,
    referencia character varying,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.pagos OWNER TO agrosoft;

--
-- Name: pagos_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.pagos_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.pagos_id_seq OWNER TO agrosoft;

--
-- Name: pagos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.pagos_id_seq OWNED BY public.pagos.id;


--
-- Name: permisos; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.permisos (
    id integer NOT NULL,
    nombre character varying NOT NULL,
    descripcion character varying NOT NULL,
    estado character varying NOT NULL,
    "createdAt" timestamp without time zone DEFAULT now() NOT NULL,
    "updatedAt" timestamp without time zone DEFAULT now() NOT NULL,
    "deletedAt" timestamp without time zone
);


ALTER TABLE public.permisos OWNER TO agrosoft;

--
-- Name: permisos_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.permisos_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.permisos_id_seq OWNER TO agrosoft;

--
-- Name: permisos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.permisos_id_seq OWNED BY public.permisos.id;


--
-- Name: productos_agro; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.productos_agro (
    id integer NOT NULL,
    nombre character varying NOT NULL,
    unidad_base character varying NOT NULL,
    descripcion text,
    imagen text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


ALTER TABLE public.productos_agro OWNER TO agrosoft;

--
-- Name: productos_agro_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.productos_agro_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.productos_agro_id_seq OWNER TO agrosoft;

--
-- Name: productos_agro_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.productos_agro_id_seq OWNED BY public.productos_agro.id;


--
-- Name: proveedores; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.proveedores (
    id integer NOT NULL,
    nombre character varying(255) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


ALTER TABLE public.proveedores OWNER TO agrosoft;

--
-- Name: proveedores_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.proveedores_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.proveedores_id_seq OWNER TO agrosoft;

--
-- Name: proveedores_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.proveedores_id_seq OWNED BY public.proveedores.id;


--
-- Name: rol_permisos; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.rol_permisos (
    id integer NOT NULL,
    "rolId" integer NOT NULL,
    "permisoId" integer NOT NULL,
    estado character varying NOT NULL,
    "createdAt" timestamp without time zone DEFAULT now() NOT NULL,
    "updatedAt" timestamp without time zone DEFAULT now() NOT NULL,
    "deletedAt" timestamp without time zone
);


ALTER TABLE public.rol_permisos OWNER TO agrosoft;

--
-- Name: rol_permisos_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.rol_permisos_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.rol_permisos_id_seq OWNER TO agrosoft;

--
-- Name: rol_permisos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.rol_permisos_id_seq OWNED BY public.rol_permisos.id;


--
-- Name: roles; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.roles (
    id integer NOT NULL,
    nombre character varying NOT NULL,
    descripcion character varying NOT NULL,
    estado character varying NOT NULL,
    "createdAt" timestamp without time zone DEFAULT now() NOT NULL,
    "updatedAt" timestamp without time zone DEFAULT now() NOT NULL,
    "deletedAt" timestamp without time zone
);


ALTER TABLE public.roles OWNER TO agrosoft;

--
-- Name: roles_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.roles_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.roles_id_seq OWNER TO agrosoft;

--
-- Name: roles_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.roles_id_seq OWNED BY public.roles.id;


--
-- Name: usuarios; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.usuarios (
    id integer NOT NULL,
    nombre character varying NOT NULL,
    apellido character varying NOT NULL,
    identificacion character varying NOT NULL,
    "idFicha" character varying NOT NULL,
    "programaFormacionId" integer NOT NULL,
    telefono character varying NOT NULL,
    correo character varying NOT NULL,
    "passwordHash" character varying NOT NULL,
    "emailVerifiedAt" timestamp without time zone,
    estado character varying NOT NULL,
    "lastLoginAt" timestamp without time zone,
    "avatarUrl" character varying,
    "rolId" integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


ALTER TABLE public.usuarios OWNER TO agrosoft;

--
-- Name: usuarios_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.usuarios_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.usuarios_id_seq OWNER TO agrosoft;

--
-- Name: usuarios_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.usuarios_id_seq OWNED BY public.usuarios.id;


--
-- Name: usuarios_permisos; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.usuarios_permisos (
    id integer NOT NULL,
    "usuarioId" integer NOT NULL,
    "permisoId" integer NOT NULL,
    estado character varying NOT NULL,
    "createdAt" timestamp without time zone DEFAULT now() NOT NULL,
    "updatedAt" timestamp without time zone DEFAULT now() NOT NULL,
    "deletedAt" timestamp without time zone
);


ALTER TABLE public.usuarios_permisos OWNER TO agrosoft;

--
-- Name: usuarios_permisos_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.usuarios_permisos_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.usuarios_permisos_id_seq OWNER TO agrosoft;

--
-- Name: usuarios_permisos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.usuarios_permisos_id_seq OWNED BY public.usuarios_permisos.id;


--
-- Name: ventas; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.ventas (
    id integer NOT NULL,
    cliente_id integer NOT NULL,
    fecha timestamp without time zone NOT NULL,
    subtotal numeric(12,2) NOT NULL,
    impuestos numeric(12,2) NOT NULL,
    descuento numeric(12,2) NOT NULL,
    total numeric(12,2) NOT NULL,
    estado public.ventas_estado_enum DEFAULT 'ACTIVA'::public.ventas_estado_enum NOT NULL,
    usuario_id integer NOT NULL,
    anulada_por_usuario_id integer,
    fecha_anulacion timestamp without time zone,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.ventas OWNER TO agrosoft;

--
-- Name: ventas_detalles; Type: TABLE; Schema: public; Owner: agrosoft
--

CREATE TABLE public.ventas_detalles (
    id integer NOT NULL,
    venta_id integer NOT NULL,
    producto_agro_id integer NOT NULL,
    lote_produccion_id integer NOT NULL,
    cultivo_id integer NOT NULL,
    cantidad_kg numeric(12,2) NOT NULL,
    precio_unitario_kg numeric(12,2) NOT NULL,
    precio_total numeric(12,2) NOT NULL,
    costo_unitario_kg numeric(12,2) NOT NULL,
    costo_total numeric(12,2) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.ventas_detalles OWNER TO agrosoft;

--
-- Name: ventas_detalles_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.ventas_detalles_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.ventas_detalles_id_seq OWNER TO agrosoft;

--
-- Name: ventas_detalles_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.ventas_detalles_id_seq OWNED BY public.ventas_detalles.id;


--
-- Name: ventas_id_seq; Type: SEQUENCE; Schema: public; Owner: agrosoft
--

CREATE SEQUENCE public.ventas_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.ventas_id_seq OWNER TO agrosoft;

--
-- Name: ventas_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: agrosoft
--

ALTER SEQUENCE public.ventas_id_seq OWNED BY public.ventas.id;


--
-- Name: actividad_historial id_actividad_historial; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.actividad_historial ALTER COLUMN id_actividad_historial SET DEFAULT nextval('public.actividad_historial_id_actividad_historial_seq'::regclass);


--
-- Name: actividades id_actividad; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.actividades ALTER COLUMN id_actividad SET DEFAULT nextval('public.actividades_id_actividad_seq'::regclass);


--
-- Name: actividades_evidencias id_actividad_evidencia; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.actividades_evidencias ALTER COLUMN id_actividad_evidencia SET DEFAULT nextval('public.actividades_evidencias_id_actividad_evidencia_seq'::regclass);


--
-- Name: actividades_herramientas id_actividad_herramienta; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.actividades_herramientas ALTER COLUMN id_actividad_herramienta SET DEFAULT nextval('public.actividades_herramientas_id_actividad_herramienta_seq'::regclass);


--
-- Name: actividades_insumos_reserva id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.actividades_insumos_reserva ALTER COLUMN id SET DEFAULT nextval('public.actividades_insumos_reserva_id_seq'::regclass);


--
-- Name: actividades_insumos_uso id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.actividades_insumos_uso ALTER COLUMN id SET DEFAULT nextval('public.actividades_insumos_uso_id_seq'::regclass);


--
-- Name: actividades_responsables id_actividad_responsable; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.actividades_responsables ALTER COLUMN id_actividad_responsable SET DEFAULT nextval('public.actividades_responsables_id_actividad_responsable_seq'::regclass);


--
-- Name: actividades_servicios id_actividad_servicio; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.actividades_servicios ALTER COLUMN id_actividad_servicio SET DEFAULT nextval('public.actividades_servicios_id_actividad_servicio_seq'::regclass);


--
-- Name: almacenes id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.almacenes ALTER COLUMN id SET DEFAULT nextval('public.almacenes_id_seq'::regclass);


--
-- Name: categorias id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.categorias ALTER COLUMN id SET DEFAULT nextval('public.categorias_id_seq'::regclass);


--
-- Name: clientes id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.clientes ALTER COLUMN id SET DEFAULT nextval('public.clientes_id_seq'::regclass);


--
-- Name: email_codes id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.email_codes ALTER COLUMN id SET DEFAULT nextval('public.email_codes_id_seq'::regclass);


--
-- Name: facturas id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.facturas ALTER COLUMN id SET DEFAULT nextval('public.facturas_id_seq'::regclass);


--
-- Name: insumos id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.insumos ALTER COLUMN id SET DEFAULT nextval('public.insumos_id_seq'::regclass);


--
-- Name: lotes_produccion id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.lotes_produccion ALTER COLUMN id SET DEFAULT nextval('public.lotes_produccion_id_seq'::regclass);


--
-- Name: movimientos_insumos id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.movimientos_insumos ALTER COLUMN id SET DEFAULT nextval('public.movimientos_insumos_id_seq'::regclass);


--
-- Name: movimientos_produccion id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.movimientos_produccion ALTER COLUMN id SET DEFAULT nextval('public.movimientos_produccion_id_seq'::regclass);


--
-- Name: pagos id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.pagos ALTER COLUMN id SET DEFAULT nextval('public.pagos_id_seq'::regclass);


--
-- Name: permisos id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.permisos ALTER COLUMN id SET DEFAULT nextval('public.permisos_id_seq'::regclass);


--
-- Name: productos_agro id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.productos_agro ALTER COLUMN id SET DEFAULT nextval('public.productos_agro_id_seq'::regclass);


--
-- Name: proveedores id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.proveedores ALTER COLUMN id SET DEFAULT nextval('public.proveedores_id_seq'::regclass);


--
-- Name: rol_permisos id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.rol_permisos ALTER COLUMN id SET DEFAULT nextval('public.rol_permisos_id_seq'::regclass);


--
-- Name: roles id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.roles ALTER COLUMN id SET DEFAULT nextval('public.roles_id_seq'::regclass);


--
-- Name: usuarios id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.usuarios ALTER COLUMN id SET DEFAULT nextval('public.usuarios_id_seq'::regclass);


--
-- Name: usuarios_permisos id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.usuarios_permisos ALTER COLUMN id SET DEFAULT nextval('public.usuarios_permisos_id_seq'::regclass);


--
-- Name: ventas id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.ventas ALTER COLUMN id SET DEFAULT nextval('public.ventas_id_seq'::regclass);


--
-- Name: ventas_detalles id; Type: DEFAULT; Schema: public; Owner: agrosoft
--

ALTER TABLE ONLY public.ventas_detalles ALTER COLUMN id SET DEFAULT nextval('public.ventas_detalles_id_seq'::regclass);


--
-- PostgreSQL database dump complete
--

\unrestrict cnWMmcL6MGgo8E8SqYD20Ix3fiPUOSwSTeN2VvfYB51jvS32p3E8q50DvV6FuOt

