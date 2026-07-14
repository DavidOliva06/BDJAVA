--
-- PostgreSQL database dump
--

\restrict HzkboBc7E56IJwmgFMHsDA7cbTCPQd58yR3OhwsFn9qxglMZ2axf2c5oWdxip27

-- Dumped from database version 18.4
-- Dumped by pg_dump version 18.4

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
-- Name: public; Type: SCHEMA; Schema: -; Owner: -
--

-- *not* creating schema, since initdb creates it


--
-- Name: SCHEMA public; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON SCHEMA public IS '';


--
-- Name: fn_trg_auditoria_cliente(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_trg_auditoria_cliente() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    RAISE NOTICE 'ALERTA DE AUDITORÍA: Se ha registrado un nuevo comensal con Documento: %', NEW.clidoc;
    RETURN NEW;
END;
$$;


--
-- Name: fn_trg_control_combustible(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_trg_control_combustible() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    IF NEW.repgascan > 15.00 THEN
        RAISE NOTICE 'ADVERTENCIA: Carga de combustible inusual registrada para la unidad ID: %', NEW.scocod;
    END IF;
    RETURN NEW;
END;
$$;


--
-- Name: fn_trg_validar_transicion_pedido(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_trg_validar_transicion_pedido() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
DECLARE
    v_desc_old TEXT;
    v_desc_new TEXT;
BEGIN
    -- Solo interviene si el estado realmente cambia.
    IF NEW.estpedcod IS DISTINCT FROM OLD.estpedcod THEN

        SELECT estpeddes INTO v_desc_old FROM "GZZ_ESTADO_PEDIDO" WHERE estpedcod = OLD.estpedcod;
        SELECT estpeddes INTO v_desc_new FROM "GZZ_ESTADO_PEDIDO" WHERE estpedcod = NEW.estpedcod;

        -- El nuevo estado debe existir en el catálogo.
        IF v_desc_new IS NULL THEN
            RAISE EXCEPTION 'ESTADO INVÁLIDO: el código de estado % no existe en el catálogo.', NEW.estpedcod;
        END IF;

        -- Un pedido Entregado (4) o Cancelado (5) está cerrado: no admite cambios.
        IF OLD.estpedcod IN (4, 5) THEN
            RAISE EXCEPTION 'TRANSICIÓN INVÁLIDA: el pedido % ya está cerrado ("%") y no admite cambios de estado.',
                NEW.pedcod, v_desc_old;
        END IF;

        -- No se permite retroceder en el flujo (la cancelación =5 siempre avanza).
        IF NEW.estpedcod < OLD.estpedcod THEN
            RAISE EXCEPTION 'TRANSICIÓN INVÁLIDA en el pedido %: no se puede retroceder de "%" (%) a "%" (%).',
                NEW.pedcod, v_desc_old, OLD.estpedcod, v_desc_new, NEW.estpedcod;
        END IF;

        -- Transición válida: se comunica sin tocar ninguna otra tabla.
        RAISE NOTICE 'FLUJO PEDIDO %: "% (%)" -> "% (%)"  | Monto: S/. %',
            NEW.pedcod, v_desc_old, OLD.estpedcod, v_desc_new, NEW.estpedcod, NEW.pedtot;
    END IF;

    RETURN NEW;  -- BEFORE UPDATE: autoriza la actualización del propio registro.
END;
$$;


--
-- Name: pa_auditar_canales_venta(); Type: PROCEDURE; Schema: public; Owner: -
--

CREATE PROCEDURE public.pa_auditar_canales_venta()
    LANGUAGE plpgsql
    AS $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN
        SELECT canal, COUNT(*) AS compras, SUM(pedtot) AS ingresos
        FROM vw_consolidado_pedidos
        GROUP BY canal
    LOOP
        RAISE NOTICE 'CANAL COMERCIAL: % | COMPRAS: % | INGRESOS NETOS: %', r.canal, r.compras, r.ingresos;
    END LOOP;
END;
$$;


--
-- Name: pa_generar_reporte_ventas(timestamp without time zone, timestamp without time zone); Type: PROCEDURE; Schema: public; Owner: -
--

CREATE PROCEDURE public.pa_generar_reporte_ventas(IN p_fecha_inicio timestamp without time zone, IN p_fecha_fin timestamp without time zone, OUT p_total_recaudado numeric)
    LANGUAGE plpgsql
    AS $$
BEGIN
    SELECT COALESCE(SUM(pedtot), 0) INTO p_total_recaudado
    FROM "V1T_PEDIDO_CAB"
    WHERE pedfec BETWEEN p_fecha_inicio AND p_fecha_fin AND estreg = 'A';
END;
$$;


--
-- Name: pa_procesar_cierres_caja(integer); Type: PROCEDURE; Schema: public; Owner: -
--

CREATE PROCEDURE public.pa_procesar_cierres_caja(IN p_fra_id integer)
    LANGUAGE plpgsql
    AS $$
DECLARE
    v_existe INT;
BEGIN
    SELECT COUNT(*) INTO v_existe FROM "V1M_FRANQUICIA" WHERE fracod = p_fra_id;
    IF v_existe = 0 THEN
        RAISE EXCEPTION 'Error Técnico: La franquicia especificada no está dada de alta.';
    ELSE
        RAISE NOTICE 'Cierre de caja inicializado lógicamente para Franquicia ID: %', p_fra_id;
    END IF;
END;
$$;


--
-- Name: pa_tablero_operativo(); Type: PROCEDURE; Schema: public; Owner: -
--

CREATE PROCEDURE public.pa_tablero_operativo()
    LANGUAGE plpgsql
    AS $$
DECLARE
    v_total_articulos INT;
    v_total_clientes  INT;
    v_total_pedidos   INT;
    v_recaudacion     NUMERIC;
    r RECORD;
BEGIN
    -- Consulta la vista de catálogo (referencial + fundamental).
    SELECT COUNT(*) INTO v_total_articulos FROM vw_catalogo_articulos;

    -- Consulta una tabla fundamental.
    SELECT COUNT(*) INTO v_total_clientes FROM "V1M_CLIENTE" WHERE estreg = 'A';

    -- Consulta la vista consolidada (multi-join).
    SELECT COUNT(*), COALESCE(SUM(pedtot), 0) INTO v_total_pedidos, v_recaudacion
    FROM vw_consolidado_pedidos;

    RAISE NOTICE '===== TABLERO OPERATIVO EAT N GO =====';
    RAISE NOTICE 'Artículos activos en catálogo : %', v_total_articulos;
    RAISE NOTICE 'Clientes activos             : %', v_total_clientes;
    RAISE NOTICE 'Pedidos consolidados         : % (S/. %)', v_total_pedidos, v_recaudacion;
    RAISE NOTICE '----- Distribución por estado -----';

    -- Ejecuta la vista referencial de estados.
    FOR r IN SELECT estpeddes, pedidos_en_estado FROM vw_ref_estados_pedido LOOP
        RAISE NOTICE 'Estado "%": % pedido(s)', r.estpeddes, r.pedidos_en_estado;
    END LOOP;
END;
$$;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: GZZ_CANAL_PEDIDO; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."GZZ_CANAL_PEDIDO" (
    canpedcod integer NOT NULL,
    canpeddes character varying(50) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "GZZ_CANAL_PEDIDO_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: GZZ_CANAL_PEDIDO_canpedcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."GZZ_CANAL_PEDIDO_canpedcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: GZZ_CANAL_PEDIDO_canpedcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."GZZ_CANAL_PEDIDO_canpedcod_seq" OWNED BY public."GZZ_CANAL_PEDIDO".canpedcod;


--
-- Name: GZZ_ESTADO_PEDIDO; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."GZZ_ESTADO_PEDIDO" (
    estpedcod integer NOT NULL,
    estpeddes character varying(50) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "GZZ_ESTADO_PEDIDO_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: GZZ_ESTADO_PEDIDO_estpedcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."GZZ_ESTADO_PEDIDO_estpedcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: GZZ_ESTADO_PEDIDO_estpedcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."GZZ_ESTADO_PEDIDO_estpedcod_seq" OWNED BY public."GZZ_ESTADO_PEDIDO".estpedcod;


--
-- Name: GZZ_MODALIDAD_PEDIDO; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."GZZ_MODALIDAD_PEDIDO" (
    modpedcod integer NOT NULL,
    modpeddes character varying(50) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "GZZ_MODALIDAD_PEDIDO_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: GZZ_MODALIDAD_PEDIDO_modpedcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."GZZ_MODALIDAD_PEDIDO_modpedcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: GZZ_MODALIDAD_PEDIDO_modpedcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."GZZ_MODALIDAD_PEDIDO_modpedcod_seq" OWNED BY public."GZZ_MODALIDAD_PEDIDO".modpedcod;


--
-- Name: GZZ_TAMANO; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."GZZ_TAMANO" (
    tamcod integer NOT NULL,
    tamdes character varying(30) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "GZZ_TAMANO_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: GZZ_TAMANO_tamcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."GZZ_TAMANO_tamcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: GZZ_TAMANO_tamcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."GZZ_TAMANO_tamcod_seq" OWNED BY public."GZZ_TAMANO".tamcod;


--
-- Name: GZZ_TIPO_ARTICULO; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."GZZ_TIPO_ARTICULO" (
    tipartcod integer NOT NULL,
    tipartdes character varying(50) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "GZZ_TIPO_ARTICULO_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: GZZ_TIPO_ARTICULO_tipartcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."GZZ_TIPO_ARTICULO_tipartcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: GZZ_TIPO_ARTICULO_tipartcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."GZZ_TIPO_ARTICULO_tipartcod_seq" OWNED BY public."GZZ_TIPO_ARTICULO".tipartcod;


--
-- Name: GZZ_TIPO_MOVIMIENTO_STOCK; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."GZZ_TIPO_MOVIMIENTO_STOCK" (
    tipmovcod integer NOT NULL,
    tipmovdes character varying(50) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "GZZ_TIPO_MOVIMIENTO_STOCK_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: GZZ_TIPO_MOVIMIENTO_STOCK_tipmovcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."GZZ_TIPO_MOVIMIENTO_STOCK_tipmovcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: GZZ_TIPO_MOVIMIENTO_STOCK_tipmovcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."GZZ_TIPO_MOVIMIENTO_STOCK_tipmovcod_seq" OWNED BY public."GZZ_TIPO_MOVIMIENTO_STOCK".tipmovcod;


--
-- Name: GZZ_TIPO_REGLA_OBSEQUIO; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."GZZ_TIPO_REGLA_OBSEQUIO" (
    tipregobscod integer NOT NULL,
    tipregobsdes character varying(50) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "GZZ_TIPO_REGLA_OBSEQUIO_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: GZZ_TIPO_REGLA_OBSEQUIO_tipregobscod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."GZZ_TIPO_REGLA_OBSEQUIO_tipregobscod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: GZZ_TIPO_REGLA_OBSEQUIO_tipregobscod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."GZZ_TIPO_REGLA_OBSEQUIO_tipregobscod_seq" OWNED BY public."GZZ_TIPO_REGLA_OBSEQUIO".tipregobscod;


--
-- Name: V1M_ALMACEN; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1M_ALMACEN" (
    almcod integer NOT NULL,
    fracod integer NOT NULL,
    almnom character varying(100) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1M_ALMACEN_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: V1M_ALMACEN_almcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1M_ALMACEN_almcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1M_ALMACEN_almcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1M_ALMACEN_almcod_seq" OWNED BY public."V1M_ALMACEN".almcod;


--
-- Name: V1M_ARTICULO; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1M_ARTICULO" (
    artcod integer NOT NULL,
    tipartcod integer NOT NULL,
    tamcod integer,
    artnom character varying(120) NOT NULL,
    artprebas numeric(10,2) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1M_ARTICULO_artprebas_check" CHECK ((artprebas >= (0)::numeric)),
    CONSTRAINT "V1M_ARTICULO_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: V1M_ARTICULO_artcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1M_ARTICULO_artcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1M_ARTICULO_artcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1M_ARTICULO_artcod_seq" OWNED BY public."V1M_ARTICULO".artcod;


--
-- Name: V1M_CLIENTE; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1M_CLIENTE" (
    clicod integer NOT NULL,
    clidoc character varying(15),
    clinom character varying(100) NOT NULL,
    cliape character varying(100),
    clitel character varying(20),
    clidir character varying(200),
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1M_CLIENTE_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: V1M_CLIENTE_clicod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1M_CLIENTE_clicod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1M_CLIENTE_clicod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1M_CLIENTE_clicod_seq" OWNED BY public."V1M_CLIENTE".clicod;


--
-- Name: V1M_FRANQUICIA; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1M_FRANQUICIA" (
    fracod integer NOT NULL,
    franom character varying(150) NOT NULL,
    fradir character varying(200) NOT NULL,
    fraciu character varying(100) NOT NULL,
    frareg character varying(100),
    fratel character varying(20),
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1M_FRANQUICIA_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: V1M_FRANQUICIA_fracod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1M_FRANQUICIA_fracod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1M_FRANQUICIA_fracod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1M_FRANQUICIA_fracod_seq" OWNED BY public."V1M_FRANQUICIA".fracod;


--
-- Name: V1M_INGREDIENTE; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1M_INGREDIENTE" (
    ingcod integer NOT NULL,
    ingnom character varying(100) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1M_INGREDIENTE_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: V1M_INGREDIENTE_ingcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1M_INGREDIENTE_ingcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1M_INGREDIENTE_ingcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1M_INGREDIENTE_ingcod_seq" OWNED BY public."V1M_INGREDIENTE".ingcod;


--
-- Name: V1M_OBSEQUIO; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1M_OBSEQUIO" (
    obscod integer NOT NULL,
    obsdes character varying(150) NOT NULL,
    obssto integer DEFAULT 0 NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1M_OBSEQUIO_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1M_OBSEQUIO_obssto_check" CHECK ((obssto >= 0))
);


--
-- Name: V1M_OBSEQUIO_obscod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1M_OBSEQUIO_obscod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1M_OBSEQUIO_obscod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1M_OBSEQUIO_obscod_seq" OWNED BY public."V1M_OBSEQUIO".obscod;


--
-- Name: V1M_REPARTIDOR; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1M_REPARTIDOR" (
    repcod integer NOT NULL,
    repdoc character varying(15) NOT NULL,
    repnom character varying(100) NOT NULL,
    reptel character varying(20),
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1M_REPARTIDOR_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: V1M_REPARTIDOR_repcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1M_REPARTIDOR_repcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1M_REPARTIDOR_repcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1M_REPARTIDOR_repcod_seq" OWNED BY public."V1M_REPARTIDOR".repcod;


--
-- Name: V1M_SCOOTER; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1M_SCOOTER" (
    scocod integer NOT NULL,
    scopla character varying(20) NOT NULL,
    scoano integer,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1M_SCOOTER_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1M_SCOOTER_scoano_check" CHECK ((scoano >= 2000))
);


--
-- Name: V1M_SCOOTER_scocod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1M_SCOOTER_scocod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1M_SCOOTER_scocod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1M_SCOOTER_scocod_seq" OWNED BY public."V1M_SCOOTER".scocod;


--
-- Name: V1T_ARTICULO_INGREDIENTE; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_ARTICULO_INGREDIENTE" (
    artcod integer NOT NULL,
    ingcod integer NOT NULL,
    artingpre numeric(10,2) DEFAULT 0 NOT NULL,
    artingcan numeric(10,2) DEFAULT 1 NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_ARTICULO_INGREDIENTE_artingcan_check" CHECK ((artingcan > (0)::numeric)),
    CONSTRAINT "V1T_ARTICULO_INGREDIENTE_artingpre_check" CHECK ((artingpre >= (0)::numeric)),
    CONSTRAINT "V1T_ARTICULO_INGREDIENTE_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: V1T_MOVIMIENTO_STOCK; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_MOVIMIENTO_STOCK" (
    movstocod integer NOT NULL,
    almcod integer NOT NULL,
    ingcod integer NOT NULL,
    tipmovcod integer NOT NULL,
    movstofec timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    movstocan numeric(10,2) NOT NULL,
    movstoobs character varying(200),
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_MOVIMIENTO_STOCK_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1T_MOVIMIENTO_STOCK_movstocan_check" CHECK ((movstocan > (0)::numeric))
);


--
-- Name: V1T_MOVIMIENTO_STOCK_movstocod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1T_MOVIMIENTO_STOCK_movstocod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1T_MOVIMIENTO_STOCK_movstocod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1T_MOVIMIENTO_STOCK_movstocod_seq" OWNED BY public."V1T_MOVIMIENTO_STOCK".movstocod;


--
-- Name: V1T_OBSEQUIO_CLIENTE; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_OBSEQUIO_CLIENTE" (
    obsclicod integer NOT NULL,
    clicod integer NOT NULL,
    obscod integer NOT NULL,
    pedcod integer,
    obsclifec timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_OBSEQUIO_CLIENTE_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar])))
);


--
-- Name: V1T_OBSEQUIO_CLIENTE_obsclicod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1T_OBSEQUIO_CLIENTE_obsclicod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1T_OBSEQUIO_CLIENTE_obsclicod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1T_OBSEQUIO_CLIENTE_obsclicod_seq" OWNED BY public."V1T_OBSEQUIO_CLIENTE".obsclicod;


--
-- Name: V1T_PEDIDO_CAB; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_PEDIDO_CAB" (
    pedcod integer NOT NULL,
    fracod integer NOT NULL,
    clicod integer,
    canpedcod integer NOT NULL,
    modpedcod integer NOT NULL,
    estpedcod integer NOT NULL,
    pedfec timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    peddirent character varying(200),
    pedcardom numeric(10,2) DEFAULT 0 NOT NULL,
    pedmonmin numeric(10,2) DEFAULT 0 NOT NULL,
    pedtot numeric(10,2) DEFAULT 0 NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_PEDIDO_CAB_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1T_PEDIDO_CAB_pedcardom_check" CHECK ((pedcardom >= (0)::numeric)),
    CONSTRAINT "V1T_PEDIDO_CAB_pedmonmin_check" CHECK ((pedmonmin >= (0)::numeric)),
    CONSTRAINT "V1T_PEDIDO_CAB_pedtot_check" CHECK ((pedtot >= (0)::numeric))
);


--
-- Name: V1T_PEDIDO_CAB_pedcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1T_PEDIDO_CAB_pedcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1T_PEDIDO_CAB_pedcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1T_PEDIDO_CAB_pedcod_seq" OWNED BY public."V1T_PEDIDO_CAB".pedcod;


--
-- Name: V1T_PEDIDO_DET; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_PEDIDO_DET" (
    peddetcod integer NOT NULL,
    pedcod integer NOT NULL,
    artcod integer NOT NULL,
    peddetcan integer NOT NULL,
    peddetpre numeric(10,2) NOT NULL,
    peddetsub numeric(10,2) NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_PEDIDO_DET_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1T_PEDIDO_DET_peddetcan_check" CHECK ((peddetcan > 0)),
    CONSTRAINT "V1T_PEDIDO_DET_peddetpre_check" CHECK ((peddetpre >= (0)::numeric)),
    CONSTRAINT "V1T_PEDIDO_DET_peddetsub_check" CHECK ((peddetsub >= (0)::numeric))
);


--
-- Name: V1T_PEDIDO_DET_INGREDIENTE; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_PEDIDO_DET_INGREDIENTE" (
    peddetcod integer NOT NULL,
    ingcod integer NOT NULL,
    peddetingpre numeric(10,2) DEFAULT 0 NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_PEDIDO_DET_INGREDIENTE_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1T_PEDIDO_DET_INGREDIENTE_peddetingpre_check" CHECK ((peddetingpre >= (0)::numeric))
);


--
-- Name: V1T_PEDIDO_DET_peddetcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1T_PEDIDO_DET_peddetcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1T_PEDIDO_DET_peddetcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1T_PEDIDO_DET_peddetcod_seq" OWNED BY public."V1T_PEDIDO_DET".peddetcod;


--
-- Name: V1T_REGLA_OBSEQUIO; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_REGLA_OBSEQUIO" (
    regobscod integer NOT NULL,
    obscod integer NOT NULL,
    tipregobscod integer NOT NULL,
    tipartcod integer,
    regobscanmin integer,
    regobsmonmin numeric(10,2),
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_REGLA_OBSEQUIO_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1T_REGLA_OBSEQUIO_regobscanmin_check" CHECK (((regobscanmin IS NULL) OR (regobscanmin > 0))),
    CONSTRAINT "V1T_REGLA_OBSEQUIO_regobsmonmin_check" CHECK (((regobsmonmin IS NULL) OR (regobsmonmin > (0)::numeric)))
);


--
-- Name: V1T_REGLA_OBSEQUIO_regobscod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1T_REGLA_OBSEQUIO_regobscod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1T_REGLA_OBSEQUIO_regobscod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1T_REGLA_OBSEQUIO_regobscod_seq" OWNED BY public."V1T_REGLA_OBSEQUIO".regobscod;


--
-- Name: V1T_REPARTO; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_REPARTO" (
    reppedcod integer NOT NULL,
    pedcod integer NOT NULL,
    turrepcod integer NOT NULL,
    reppedfecsal timestamp without time zone,
    reppedfecent timestamp without time zone,
    reppedkmini numeric(10,2),
    reppedkmfin numeric(10,2),
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_REPARTO_check" CHECK (((reppedkmfin IS NULL) OR (reppedkmini IS NULL) OR (reppedkmfin >= reppedkmini))),
    CONSTRAINT "V1T_REPARTO_check1" CHECK (((reppedfecent IS NULL) OR (reppedfecsal IS NULL) OR (reppedfecent >= reppedfecsal))),
    CONSTRAINT "V1T_REPARTO_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1T_REPARTO_reppedkmini_check" CHECK (((reppedkmini IS NULL) OR (reppedkmini >= (0)::numeric)))
);


--
-- Name: V1T_REPARTO_reppedcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1T_REPARTO_reppedcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1T_REPARTO_reppedcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1T_REPARTO_reppedcod_seq" OWNED BY public."V1T_REPARTO".reppedcod;


--
-- Name: V1T_REPOSTAJE; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_REPOSTAJE" (
    repgascod integer NOT NULL,
    scocod integer NOT NULL,
    repgasfec timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    repgaskm numeric(10,2) NOT NULL,
    repgascan numeric(10,2),
    repgascos numeric(10,2) NOT NULL,
    repgasbol character varying(50),
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_REPOSTAJE_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1T_REPOSTAJE_repgascan_check" CHECK (((repgascan IS NULL) OR (repgascan > (0)::numeric))),
    CONSTRAINT "V1T_REPOSTAJE_repgascos_check" CHECK ((repgascos >= (0)::numeric)),
    CONSTRAINT "V1T_REPOSTAJE_repgaskm_check" CHECK ((repgaskm >= (0)::numeric))
);


--
-- Name: V1T_REPOSTAJE_repgascod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1T_REPOSTAJE_repgascod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1T_REPOSTAJE_repgascod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1T_REPOSTAJE_repgascod_seq" OWNED BY public."V1T_REPOSTAJE".repgascod;


--
-- Name: V1T_STOCK; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_STOCK" (
    almcod integer NOT NULL,
    ingcod integer NOT NULL,
    stoact numeric(10,2) DEFAULT 0 NOT NULL,
    stomin numeric(10,2) DEFAULT 0 NOT NULL,
    stoseg numeric(10,2) DEFAULT 0 NOT NULL,
    stomax numeric(10,2) DEFAULT 0 NOT NULL,
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_STOCK_check" CHECK ((stomax >= stomin)),
    CONSTRAINT "V1T_STOCK_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1T_STOCK_stomax_check" CHECK ((stomax >= (0)::numeric)),
    CONSTRAINT "V1T_STOCK_stomin_check" CHECK ((stomin >= (0)::numeric)),
    CONSTRAINT "V1T_STOCK_stoseg_check" CHECK ((stoseg >= (0)::numeric))
);


--
-- Name: V1T_TURNO_REPARTIDOR; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."V1T_TURNO_REPARTIDOR" (
    turrepcod integer NOT NULL,
    repcod integer NOT NULL,
    scocod integer NOT NULL,
    turrepfec date DEFAULT CURRENT_DATE NOT NULL,
    turrepkmini numeric(10,2) NOT NULL,
    turrepkmfin numeric(10,2),
    estreg character(1) DEFAULT 'A'::bpchar NOT NULL,
    CONSTRAINT "V1T_TURNO_REPARTIDOR_check" CHECK (((turrepkmfin IS NULL) OR (turrepkmfin >= turrepkmini))),
    CONSTRAINT "V1T_TURNO_REPARTIDOR_estreg_check" CHECK ((estreg = ANY (ARRAY['A'::bpchar, 'I'::bpchar]))),
    CONSTRAINT "V1T_TURNO_REPARTIDOR_turrepkmini_check" CHECK ((turrepkmini >= (0)::numeric))
);


--
-- Name: V1T_TURNO_REPARTIDOR_turrepcod_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public."V1T_TURNO_REPARTIDOR_turrepcod_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: V1T_TURNO_REPARTIDOR_turrepcod_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public."V1T_TURNO_REPARTIDOR_turrepcod_seq" OWNED BY public."V1T_TURNO_REPARTIDOR".turrepcod;


--
-- Name: vw_catalogo_articulos; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.vw_catalogo_articulos AS
 SELECT a.artcod,
    a.artnom,
    a.artprebas,
    t.tipartdes,
    a.estreg
   FROM (public."V1M_ARTICULO" a
     JOIN public."GZZ_TIPO_ARTICULO" t ON ((a.tipartcod = t.tipartcod)))
  WHERE (a.estreg = 'A'::bpchar);


--
-- Name: vw_consolidado_pedidos; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.vw_consolidado_pedidos AS
 SELECT p.pedcod,
    f.franom,
    COALESCE((((c.clinom)::text || ' '::text) || (c.cliape)::text), 'Cliente Genérico'::text) AS cliente,
    cp.canpeddes AS canal,
    mp.modpeddes AS modalidad,
    ep.estpeddes AS estado,
    p.pedfec,
    p.pedtot
   FROM (((((public."V1T_PEDIDO_CAB" p
     JOIN public."V1M_FRANQUICIA" f ON ((p.fracod = f.fracod)))
     LEFT JOIN public."V1M_CLIENTE" c ON ((p.clicod = c.clicod)))
     JOIN public."GZZ_CANAL_PEDIDO" cp ON ((p.canpedcod = cp.canpedcod)))
     JOIN public."GZZ_MODALIDAD_PEDIDO" mp ON ((p.modpedcod = mp.modpedcod)))
     JOIN public."GZZ_ESTADO_PEDIDO" ep ON ((p.estpedcod = ep.estpedcod)));


--
-- Name: vw_fund_cliente_pedidos; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.vw_fund_cliente_pedidos AS
 SELECT c.clicod,
    (((c.clinom)::text || ' '::text) || (c.cliape)::text) AS cliente,
    c.clidoc,
    p.pedcod,
    cp.canpeddes AS canal,
    mp.modpeddes AS modalidad,
    ep.estpeddes AS estado,
    p.pedfec,
    p.pedtot
   FROM ((((public."V1M_CLIENTE" c
     JOIN public."V1T_PEDIDO_CAB" p ON ((p.clicod = c.clicod)))
     JOIN public."GZZ_CANAL_PEDIDO" cp ON ((p.canpedcod = cp.canpedcod)))
     JOIN public."GZZ_MODALIDAD_PEDIDO" mp ON ((p.modpedcod = mp.modpedcod)))
     JOIN public."GZZ_ESTADO_PEDIDO" ep ON ((p.estpedcod = ep.estpedcod)))
  ORDER BY c.clicod, p.pedcod;


--
-- Name: vw_fund_clientes; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.vw_fund_clientes AS
 SELECT clicod,
    clidoc,
    clinom,
    cliape,
    clitel,
    clidir,
    estreg
   FROM public."V1M_CLIENTE" c
  ORDER BY clicod;


--
-- Name: vw_recetario_detallado; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.vw_recetario_detallado AS
 SELECT a.artnom,
    i.ingnom,
    ai.artingcan,
    ai.artingpre
   FROM ((public."V1T_ARTICULO_INGREDIENTE" ai
     JOIN public."V1M_ARTICULO" a ON ((ai.artcod = a.artcod)))
     JOIN public."V1M_INGREDIENTE" i ON ((ai.ingcod = i.ingcod)))
  WHERE (ai.estreg = 'A'::bpchar);


--
-- Name: vw_ref_canales_pedido; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.vw_ref_canales_pedido AS
 SELECT cp.canpedcod,
    cp.canpeddes,
    cp.estreg,
    count(p.pedcod) AS total_pedidos,
    COALESCE(sum(p.pedtot), (0)::numeric) AS recaudacion,
    COALESCE(avg(p.pedtot), (0)::numeric) AS ticket_promedio
   FROM (public."GZZ_CANAL_PEDIDO" cp
     LEFT JOIN public."V1T_PEDIDO_CAB" p ON ((p.canpedcod = cp.canpedcod)))
  GROUP BY cp.canpedcod, cp.canpeddes, cp.estreg
  ORDER BY cp.canpedcod;


--
-- Name: vw_ref_estados_pedido; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.vw_ref_estados_pedido AS
 SELECT e.estpedcod,
    e.estpeddes,
    e.estreg,
    count(p.pedcod) AS pedidos_en_estado
   FROM (public."GZZ_ESTADO_PEDIDO" e
     LEFT JOIN public."V1T_PEDIDO_CAB" p ON ((p.estpedcod = e.estpedcod)))
  GROUP BY e.estpedcod, e.estpeddes, e.estreg
  ORDER BY e.estpedcod;


--
-- Name: GZZ_CANAL_PEDIDO canpedcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_CANAL_PEDIDO" ALTER COLUMN canpedcod SET DEFAULT nextval('public."GZZ_CANAL_PEDIDO_canpedcod_seq"'::regclass);


--
-- Name: GZZ_ESTADO_PEDIDO estpedcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_ESTADO_PEDIDO" ALTER COLUMN estpedcod SET DEFAULT nextval('public."GZZ_ESTADO_PEDIDO_estpedcod_seq"'::regclass);


--
-- Name: GZZ_MODALIDAD_PEDIDO modpedcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_MODALIDAD_PEDIDO" ALTER COLUMN modpedcod SET DEFAULT nextval('public."GZZ_MODALIDAD_PEDIDO_modpedcod_seq"'::regclass);


--
-- Name: GZZ_TAMANO tamcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TAMANO" ALTER COLUMN tamcod SET DEFAULT nextval('public."GZZ_TAMANO_tamcod_seq"'::regclass);


--
-- Name: GZZ_TIPO_ARTICULO tipartcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TIPO_ARTICULO" ALTER COLUMN tipartcod SET DEFAULT nextval('public."GZZ_TIPO_ARTICULO_tipartcod_seq"'::regclass);


--
-- Name: GZZ_TIPO_MOVIMIENTO_STOCK tipmovcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TIPO_MOVIMIENTO_STOCK" ALTER COLUMN tipmovcod SET DEFAULT nextval('public."GZZ_TIPO_MOVIMIENTO_STOCK_tipmovcod_seq"'::regclass);


--
-- Name: GZZ_TIPO_REGLA_OBSEQUIO tipregobscod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TIPO_REGLA_OBSEQUIO" ALTER COLUMN tipregobscod SET DEFAULT nextval('public."GZZ_TIPO_REGLA_OBSEQUIO_tipregobscod_seq"'::regclass);


--
-- Name: V1M_ALMACEN almcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_ALMACEN" ALTER COLUMN almcod SET DEFAULT nextval('public."V1M_ALMACEN_almcod_seq"'::regclass);


--
-- Name: V1M_ARTICULO artcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_ARTICULO" ALTER COLUMN artcod SET DEFAULT nextval('public."V1M_ARTICULO_artcod_seq"'::regclass);


--
-- Name: V1M_CLIENTE clicod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_CLIENTE" ALTER COLUMN clicod SET DEFAULT nextval('public."V1M_CLIENTE_clicod_seq"'::regclass);


--
-- Name: V1M_FRANQUICIA fracod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_FRANQUICIA" ALTER COLUMN fracod SET DEFAULT nextval('public."V1M_FRANQUICIA_fracod_seq"'::regclass);


--
-- Name: V1M_INGREDIENTE ingcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_INGREDIENTE" ALTER COLUMN ingcod SET DEFAULT nextval('public."V1M_INGREDIENTE_ingcod_seq"'::regclass);


--
-- Name: V1M_OBSEQUIO obscod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_OBSEQUIO" ALTER COLUMN obscod SET DEFAULT nextval('public."V1M_OBSEQUIO_obscod_seq"'::regclass);


--
-- Name: V1M_REPARTIDOR repcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_REPARTIDOR" ALTER COLUMN repcod SET DEFAULT nextval('public."V1M_REPARTIDOR_repcod_seq"'::regclass);


--
-- Name: V1M_SCOOTER scocod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_SCOOTER" ALTER COLUMN scocod SET DEFAULT nextval('public."V1M_SCOOTER_scocod_seq"'::regclass);


--
-- Name: V1T_MOVIMIENTO_STOCK movstocod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_MOVIMIENTO_STOCK" ALTER COLUMN movstocod SET DEFAULT nextval('public."V1T_MOVIMIENTO_STOCK_movstocod_seq"'::regclass);


--
-- Name: V1T_OBSEQUIO_CLIENTE obsclicod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_OBSEQUIO_CLIENTE" ALTER COLUMN obsclicod SET DEFAULT nextval('public."V1T_OBSEQUIO_CLIENTE_obsclicod_seq"'::regclass);


--
-- Name: V1T_PEDIDO_CAB pedcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_CAB" ALTER COLUMN pedcod SET DEFAULT nextval('public."V1T_PEDIDO_CAB_pedcod_seq"'::regclass);


--
-- Name: V1T_PEDIDO_DET peddetcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_DET" ALTER COLUMN peddetcod SET DEFAULT nextval('public."V1T_PEDIDO_DET_peddetcod_seq"'::regclass);


--
-- Name: V1T_REGLA_OBSEQUIO regobscod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REGLA_OBSEQUIO" ALTER COLUMN regobscod SET DEFAULT nextval('public."V1T_REGLA_OBSEQUIO_regobscod_seq"'::regclass);


--
-- Name: V1T_REPARTO reppedcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REPARTO" ALTER COLUMN reppedcod SET DEFAULT nextval('public."V1T_REPARTO_reppedcod_seq"'::regclass);


--
-- Name: V1T_REPOSTAJE repgascod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REPOSTAJE" ALTER COLUMN repgascod SET DEFAULT nextval('public."V1T_REPOSTAJE_repgascod_seq"'::regclass);


--
-- Name: V1T_TURNO_REPARTIDOR turrepcod; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_TURNO_REPARTIDOR" ALTER COLUMN turrepcod SET DEFAULT nextval('public."V1T_TURNO_REPARTIDOR_turrepcod_seq"'::regclass);


--
-- Name: GZZ_CANAL_PEDIDO GZZ_CANAL_PEDIDO_canpeddes_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_CANAL_PEDIDO"
    ADD CONSTRAINT "GZZ_CANAL_PEDIDO_canpeddes_key" UNIQUE (canpeddes);


--
-- Name: GZZ_CANAL_PEDIDO GZZ_CANAL_PEDIDO_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_CANAL_PEDIDO"
    ADD CONSTRAINT "GZZ_CANAL_PEDIDO_pkey" PRIMARY KEY (canpedcod);


--
-- Name: GZZ_ESTADO_PEDIDO GZZ_ESTADO_PEDIDO_estpeddes_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_ESTADO_PEDIDO"
    ADD CONSTRAINT "GZZ_ESTADO_PEDIDO_estpeddes_key" UNIQUE (estpeddes);


--
-- Name: GZZ_ESTADO_PEDIDO GZZ_ESTADO_PEDIDO_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_ESTADO_PEDIDO"
    ADD CONSTRAINT "GZZ_ESTADO_PEDIDO_pkey" PRIMARY KEY (estpedcod);


--
-- Name: GZZ_MODALIDAD_PEDIDO GZZ_MODALIDAD_PEDIDO_modpeddes_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_MODALIDAD_PEDIDO"
    ADD CONSTRAINT "GZZ_MODALIDAD_PEDIDO_modpeddes_key" UNIQUE (modpeddes);


--
-- Name: GZZ_MODALIDAD_PEDIDO GZZ_MODALIDAD_PEDIDO_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_MODALIDAD_PEDIDO"
    ADD CONSTRAINT "GZZ_MODALIDAD_PEDIDO_pkey" PRIMARY KEY (modpedcod);


--
-- Name: GZZ_TAMANO GZZ_TAMANO_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TAMANO"
    ADD CONSTRAINT "GZZ_TAMANO_pkey" PRIMARY KEY (tamcod);


--
-- Name: GZZ_TAMANO GZZ_TAMANO_tamdes_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TAMANO"
    ADD CONSTRAINT "GZZ_TAMANO_tamdes_key" UNIQUE (tamdes);


--
-- Name: GZZ_TIPO_ARTICULO GZZ_TIPO_ARTICULO_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TIPO_ARTICULO"
    ADD CONSTRAINT "GZZ_TIPO_ARTICULO_pkey" PRIMARY KEY (tipartcod);


--
-- Name: GZZ_TIPO_ARTICULO GZZ_TIPO_ARTICULO_tipartdes_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TIPO_ARTICULO"
    ADD CONSTRAINT "GZZ_TIPO_ARTICULO_tipartdes_key" UNIQUE (tipartdes);


--
-- Name: GZZ_TIPO_MOVIMIENTO_STOCK GZZ_TIPO_MOVIMIENTO_STOCK_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TIPO_MOVIMIENTO_STOCK"
    ADD CONSTRAINT "GZZ_TIPO_MOVIMIENTO_STOCK_pkey" PRIMARY KEY (tipmovcod);


--
-- Name: GZZ_TIPO_MOVIMIENTO_STOCK GZZ_TIPO_MOVIMIENTO_STOCK_tipmovdes_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TIPO_MOVIMIENTO_STOCK"
    ADD CONSTRAINT "GZZ_TIPO_MOVIMIENTO_STOCK_tipmovdes_key" UNIQUE (tipmovdes);


--
-- Name: GZZ_TIPO_REGLA_OBSEQUIO GZZ_TIPO_REGLA_OBSEQUIO_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TIPO_REGLA_OBSEQUIO"
    ADD CONSTRAINT "GZZ_TIPO_REGLA_OBSEQUIO_pkey" PRIMARY KEY (tipregobscod);


--
-- Name: GZZ_TIPO_REGLA_OBSEQUIO GZZ_TIPO_REGLA_OBSEQUIO_tipregobsdes_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."GZZ_TIPO_REGLA_OBSEQUIO"
    ADD CONSTRAINT "GZZ_TIPO_REGLA_OBSEQUIO_tipregobsdes_key" UNIQUE (tipregobsdes);


--
-- Name: V1M_ALMACEN V1M_ALMACEN_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_ALMACEN"
    ADD CONSTRAINT "V1M_ALMACEN_pkey" PRIMARY KEY (almcod);


--
-- Name: V1M_ARTICULO V1M_ARTICULO_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_ARTICULO"
    ADD CONSTRAINT "V1M_ARTICULO_pkey" PRIMARY KEY (artcod);


--
-- Name: V1M_CLIENTE V1M_CLIENTE_clidoc_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_CLIENTE"
    ADD CONSTRAINT "V1M_CLIENTE_clidoc_key" UNIQUE (clidoc);


--
-- Name: V1M_CLIENTE V1M_CLIENTE_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_CLIENTE"
    ADD CONSTRAINT "V1M_CLIENTE_pkey" PRIMARY KEY (clicod);


--
-- Name: V1M_FRANQUICIA V1M_FRANQUICIA_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_FRANQUICIA"
    ADD CONSTRAINT "V1M_FRANQUICIA_pkey" PRIMARY KEY (fracod);


--
-- Name: V1M_INGREDIENTE V1M_INGREDIENTE_ingnom_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_INGREDIENTE"
    ADD CONSTRAINT "V1M_INGREDIENTE_ingnom_key" UNIQUE (ingnom);


--
-- Name: V1M_INGREDIENTE V1M_INGREDIENTE_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_INGREDIENTE"
    ADD CONSTRAINT "V1M_INGREDIENTE_pkey" PRIMARY KEY (ingcod);


--
-- Name: V1M_OBSEQUIO V1M_OBSEQUIO_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_OBSEQUIO"
    ADD CONSTRAINT "V1M_OBSEQUIO_pkey" PRIMARY KEY (obscod);


--
-- Name: V1M_REPARTIDOR V1M_REPARTIDOR_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_REPARTIDOR"
    ADD CONSTRAINT "V1M_REPARTIDOR_pkey" PRIMARY KEY (repcod);


--
-- Name: V1M_REPARTIDOR V1M_REPARTIDOR_repdoc_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_REPARTIDOR"
    ADD CONSTRAINT "V1M_REPARTIDOR_repdoc_key" UNIQUE (repdoc);


--
-- Name: V1M_SCOOTER V1M_SCOOTER_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_SCOOTER"
    ADD CONSTRAINT "V1M_SCOOTER_pkey" PRIMARY KEY (scocod);


--
-- Name: V1M_SCOOTER V1M_SCOOTER_scopla_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_SCOOTER"
    ADD CONSTRAINT "V1M_SCOOTER_scopla_key" UNIQUE (scopla);


--
-- Name: V1T_ARTICULO_INGREDIENTE V1T_ARTICULO_INGREDIENTE_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_ARTICULO_INGREDIENTE"
    ADD CONSTRAINT "V1T_ARTICULO_INGREDIENTE_pkey" PRIMARY KEY (artcod, ingcod);


--
-- Name: V1T_MOVIMIENTO_STOCK V1T_MOVIMIENTO_STOCK_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_MOVIMIENTO_STOCK"
    ADD CONSTRAINT "V1T_MOVIMIENTO_STOCK_pkey" PRIMARY KEY (movstocod);


--
-- Name: V1T_OBSEQUIO_CLIENTE V1T_OBSEQUIO_CLIENTE_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_OBSEQUIO_CLIENTE"
    ADD CONSTRAINT "V1T_OBSEQUIO_CLIENTE_pkey" PRIMARY KEY (obsclicod);


--
-- Name: V1T_PEDIDO_CAB V1T_PEDIDO_CAB_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_CAB"
    ADD CONSTRAINT "V1T_PEDIDO_CAB_pkey" PRIMARY KEY (pedcod);


--
-- Name: V1T_PEDIDO_DET_INGREDIENTE V1T_PEDIDO_DET_INGREDIENTE_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_DET_INGREDIENTE"
    ADD CONSTRAINT "V1T_PEDIDO_DET_INGREDIENTE_pkey" PRIMARY KEY (peddetcod, ingcod);


--
-- Name: V1T_PEDIDO_DET V1T_PEDIDO_DET_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_DET"
    ADD CONSTRAINT "V1T_PEDIDO_DET_pkey" PRIMARY KEY (peddetcod);


--
-- Name: V1T_REGLA_OBSEQUIO V1T_REGLA_OBSEQUIO_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REGLA_OBSEQUIO"
    ADD CONSTRAINT "V1T_REGLA_OBSEQUIO_pkey" PRIMARY KEY (regobscod);


--
-- Name: V1T_REPARTO V1T_REPARTO_pedcod_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REPARTO"
    ADD CONSTRAINT "V1T_REPARTO_pedcod_key" UNIQUE (pedcod);


--
-- Name: V1T_REPARTO V1T_REPARTO_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REPARTO"
    ADD CONSTRAINT "V1T_REPARTO_pkey" PRIMARY KEY (reppedcod);


--
-- Name: V1T_REPOSTAJE V1T_REPOSTAJE_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REPOSTAJE"
    ADD CONSTRAINT "V1T_REPOSTAJE_pkey" PRIMARY KEY (repgascod);


--
-- Name: V1T_STOCK V1T_STOCK_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_STOCK"
    ADD CONSTRAINT "V1T_STOCK_pkey" PRIMARY KEY (almcod, ingcod);


--
-- Name: V1T_TURNO_REPARTIDOR V1T_TURNO_REPARTIDOR_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_TURNO_REPARTIDOR"
    ADD CONSTRAINT "V1T_TURNO_REPARTIDOR_pkey" PRIMARY KEY (turrepcod);


--
-- Name: V1M_CLIENTE trg_auditoria_cliente; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_auditoria_cliente AFTER INSERT ON public."V1M_CLIENTE" FOR EACH ROW EXECUTE FUNCTION public.fn_trg_auditoria_cliente();


--
-- Name: V1T_REPOSTAJE trg_control_combustible; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_control_combustible BEFORE INSERT ON public."V1T_REPOSTAJE" FOR EACH ROW EXECUTE FUNCTION public.fn_trg_control_combustible();


--
-- Name: V1T_PEDIDO_CAB trg_validar_transicion_pedido; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_validar_transicion_pedido BEFORE UPDATE ON public."V1T_PEDIDO_CAB" FOR EACH ROW EXECUTE FUNCTION public.fn_trg_validar_transicion_pedido();


--
-- Name: V1M_ALMACEN V1M_ALMACEN_fracod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_ALMACEN"
    ADD CONSTRAINT "V1M_ALMACEN_fracod_fkey" FOREIGN KEY (fracod) REFERENCES public."V1M_FRANQUICIA"(fracod);


--
-- Name: V1M_ARTICULO V1M_ARTICULO_tamcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_ARTICULO"
    ADD CONSTRAINT "V1M_ARTICULO_tamcod_fkey" FOREIGN KEY (tamcod) REFERENCES public."GZZ_TAMANO"(tamcod);


--
-- Name: V1M_ARTICULO V1M_ARTICULO_tipartcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1M_ARTICULO"
    ADD CONSTRAINT "V1M_ARTICULO_tipartcod_fkey" FOREIGN KEY (tipartcod) REFERENCES public."GZZ_TIPO_ARTICULO"(tipartcod);


--
-- Name: V1T_ARTICULO_INGREDIENTE V1T_ARTICULO_INGREDIENTE_artcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_ARTICULO_INGREDIENTE"
    ADD CONSTRAINT "V1T_ARTICULO_INGREDIENTE_artcod_fkey" FOREIGN KEY (artcod) REFERENCES public."V1M_ARTICULO"(artcod);


--
-- Name: V1T_ARTICULO_INGREDIENTE V1T_ARTICULO_INGREDIENTE_ingcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_ARTICULO_INGREDIENTE"
    ADD CONSTRAINT "V1T_ARTICULO_INGREDIENTE_ingcod_fkey" FOREIGN KEY (ingcod) REFERENCES public."V1M_INGREDIENTE"(ingcod);


--
-- Name: V1T_MOVIMIENTO_STOCK V1T_MOVIMIENTO_STOCK_almcod_ingcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_MOVIMIENTO_STOCK"
    ADD CONSTRAINT "V1T_MOVIMIENTO_STOCK_almcod_ingcod_fkey" FOREIGN KEY (almcod, ingcod) REFERENCES public."V1T_STOCK"(almcod, ingcod);


--
-- Name: V1T_MOVIMIENTO_STOCK V1T_MOVIMIENTO_STOCK_tipmovcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_MOVIMIENTO_STOCK"
    ADD CONSTRAINT "V1T_MOVIMIENTO_STOCK_tipmovcod_fkey" FOREIGN KEY (tipmovcod) REFERENCES public."GZZ_TIPO_MOVIMIENTO_STOCK"(tipmovcod);


--
-- Name: V1T_OBSEQUIO_CLIENTE V1T_OBSEQUIO_CLIENTE_clicod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_OBSEQUIO_CLIENTE"
    ADD CONSTRAINT "V1T_OBSEQUIO_CLIENTE_clicod_fkey" FOREIGN KEY (clicod) REFERENCES public."V1M_CLIENTE"(clicod);


--
-- Name: V1T_OBSEQUIO_CLIENTE V1T_OBSEQUIO_CLIENTE_obscod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_OBSEQUIO_CLIENTE"
    ADD CONSTRAINT "V1T_OBSEQUIO_CLIENTE_obscod_fkey" FOREIGN KEY (obscod) REFERENCES public."V1M_OBSEQUIO"(obscod);


--
-- Name: V1T_OBSEQUIO_CLIENTE V1T_OBSEQUIO_CLIENTE_pedcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_OBSEQUIO_CLIENTE"
    ADD CONSTRAINT "V1T_OBSEQUIO_CLIENTE_pedcod_fkey" FOREIGN KEY (pedcod) REFERENCES public."V1T_PEDIDO_CAB"(pedcod);


--
-- Name: V1T_PEDIDO_CAB V1T_PEDIDO_CAB_canpedcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_CAB"
    ADD CONSTRAINT "V1T_PEDIDO_CAB_canpedcod_fkey" FOREIGN KEY (canpedcod) REFERENCES public."GZZ_CANAL_PEDIDO"(canpedcod);


--
-- Name: V1T_PEDIDO_CAB V1T_PEDIDO_CAB_clicod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_CAB"
    ADD CONSTRAINT "V1T_PEDIDO_CAB_clicod_fkey" FOREIGN KEY (clicod) REFERENCES public."V1M_CLIENTE"(clicod);


--
-- Name: V1T_PEDIDO_CAB V1T_PEDIDO_CAB_estpedcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_CAB"
    ADD CONSTRAINT "V1T_PEDIDO_CAB_estpedcod_fkey" FOREIGN KEY (estpedcod) REFERENCES public."GZZ_ESTADO_PEDIDO"(estpedcod);


--
-- Name: V1T_PEDIDO_CAB V1T_PEDIDO_CAB_fracod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_CAB"
    ADD CONSTRAINT "V1T_PEDIDO_CAB_fracod_fkey" FOREIGN KEY (fracod) REFERENCES public."V1M_FRANQUICIA"(fracod);


--
-- Name: V1T_PEDIDO_CAB V1T_PEDIDO_CAB_modpedcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_CAB"
    ADD CONSTRAINT "V1T_PEDIDO_CAB_modpedcod_fkey" FOREIGN KEY (modpedcod) REFERENCES public."GZZ_MODALIDAD_PEDIDO"(modpedcod);


--
-- Name: V1T_PEDIDO_DET_INGREDIENTE V1T_PEDIDO_DET_INGREDIENTE_ingcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_DET_INGREDIENTE"
    ADD CONSTRAINT "V1T_PEDIDO_DET_INGREDIENTE_ingcod_fkey" FOREIGN KEY (ingcod) REFERENCES public."V1M_INGREDIENTE"(ingcod);


--
-- Name: V1T_PEDIDO_DET_INGREDIENTE V1T_PEDIDO_DET_INGREDIENTE_peddetcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_DET_INGREDIENTE"
    ADD CONSTRAINT "V1T_PEDIDO_DET_INGREDIENTE_peddetcod_fkey" FOREIGN KEY (peddetcod) REFERENCES public."V1T_PEDIDO_DET"(peddetcod);


--
-- Name: V1T_PEDIDO_DET V1T_PEDIDO_DET_artcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_DET"
    ADD CONSTRAINT "V1T_PEDIDO_DET_artcod_fkey" FOREIGN KEY (artcod) REFERENCES public."V1M_ARTICULO"(artcod);


--
-- Name: V1T_PEDIDO_DET V1T_PEDIDO_DET_pedcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_PEDIDO_DET"
    ADD CONSTRAINT "V1T_PEDIDO_DET_pedcod_fkey" FOREIGN KEY (pedcod) REFERENCES public."V1T_PEDIDO_CAB"(pedcod);


--
-- Name: V1T_REGLA_OBSEQUIO V1T_REGLA_OBSEQUIO_obscod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REGLA_OBSEQUIO"
    ADD CONSTRAINT "V1T_REGLA_OBSEQUIO_obscod_fkey" FOREIGN KEY (obscod) REFERENCES public."V1M_OBSEQUIO"(obscod);


--
-- Name: V1T_REGLA_OBSEQUIO V1T_REGLA_OBSEQUIO_tipartcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REGLA_OBSEQUIO"
    ADD CONSTRAINT "V1T_REGLA_OBSEQUIO_tipartcod_fkey" FOREIGN KEY (tipartcod) REFERENCES public."GZZ_TIPO_ARTICULO"(tipartcod);


--
-- Name: V1T_REGLA_OBSEQUIO V1T_REGLA_OBSEQUIO_tipregobscod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REGLA_OBSEQUIO"
    ADD CONSTRAINT "V1T_REGLA_OBSEQUIO_tipregobscod_fkey" FOREIGN KEY (tipregobscod) REFERENCES public."GZZ_TIPO_REGLA_OBSEQUIO"(tipregobscod);


--
-- Name: V1T_REPARTO V1T_REPARTO_pedcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REPARTO"
    ADD CONSTRAINT "V1T_REPARTO_pedcod_fkey" FOREIGN KEY (pedcod) REFERENCES public."V1T_PEDIDO_CAB"(pedcod);


--
-- Name: V1T_REPARTO V1T_REPARTO_turrepcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REPARTO"
    ADD CONSTRAINT "V1T_REPARTO_turrepcod_fkey" FOREIGN KEY (turrepcod) REFERENCES public."V1T_TURNO_REPARTIDOR"(turrepcod);


--
-- Name: V1T_REPOSTAJE V1T_REPOSTAJE_scocod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_REPOSTAJE"
    ADD CONSTRAINT "V1T_REPOSTAJE_scocod_fkey" FOREIGN KEY (scocod) REFERENCES public."V1M_SCOOTER"(scocod);


--
-- Name: V1T_STOCK V1T_STOCK_almcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_STOCK"
    ADD CONSTRAINT "V1T_STOCK_almcod_fkey" FOREIGN KEY (almcod) REFERENCES public."V1M_ALMACEN"(almcod);


--
-- Name: V1T_STOCK V1T_STOCK_ingcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_STOCK"
    ADD CONSTRAINT "V1T_STOCK_ingcod_fkey" FOREIGN KEY (ingcod) REFERENCES public."V1M_INGREDIENTE"(ingcod);


--
-- Name: V1T_TURNO_REPARTIDOR V1T_TURNO_REPARTIDOR_repcod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_TURNO_REPARTIDOR"
    ADD CONSTRAINT "V1T_TURNO_REPARTIDOR_repcod_fkey" FOREIGN KEY (repcod) REFERENCES public."V1M_REPARTIDOR"(repcod);


--
-- Name: V1T_TURNO_REPARTIDOR V1T_TURNO_REPARTIDOR_scocod_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."V1T_TURNO_REPARTIDOR"
    ADD CONSTRAINT "V1T_TURNO_REPARTIDOR_scocod_fkey" FOREIGN KEY (scocod) REFERENCES public."V1M_SCOOTER"(scocod);


--
-- PostgreSQL database dump complete
--

\unrestrict HzkboBc7E56IJwmgFMHsDA7cbTCPQd58yR3OhwsFn9qxglMZ2axf2c5oWdxip27

