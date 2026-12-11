--
-- PostgreSQL database dump
--

\restrict T02AAFe0HWTCYad4e4RnucOJZsroU4BAtPA2ZR3peU0gm0yLYmfieGIetIPnzDT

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
-- Data for Name: actividad_historial; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.actividad_historial (id_actividad_historial, id_actividad, accion, estado_anterior, estado_nuevo, id_usuario, observaciones, fecha_registro) FROM stdin;
\.


--
-- Data for Name: actividades; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.actividades (id_actividad, titulo, descripcion, tipo_actividad, estado, prioridad, fecha_programada, fecha_inicio, fecha_fin, id_cultivo_real, fecha_creacion, fecha_actualizacion) FROM stdin;
\.


--
-- Data for Name: actividades_evidencias; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.actividades_evidencias (id_actividad_evidencia, id_actividad, tipo_evidencia, archivo_url, descripcion, observaciones, fecha_registro) FROM stdin;
\.


--
-- Data for Name: actividades_herramientas; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.actividades_herramientas (id_actividad_herramienta, id_actividad, nombre_herramienta, cantidad, unidad_medida, estado_uso, observaciones) FROM stdin;
\.


--
-- Data for Name: actividades_insumos_reserva; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.actividades_insumos_reserva (id, "actividadId", "insumoId", "cantidadReservada", created_at, updated_at, deleted_at) FROM stdin;
\.


--
-- Data for Name: actividades_insumos_uso; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.actividades_insumos_uso (id, "actividadId", "insumoId", "cantidadUsada", "costoUnitarioUso", "costoTotal", created_at, updated_at, deleted_at) FROM stdin;
\.


--
-- Data for Name: actividades_responsables; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.actividades_responsables (id_actividad_responsable, id_actividad, id_usuario, rol, estado_asignacion) FROM stdin;
\.


--
-- Data for Name: actividades_servicios; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.actividades_servicios (id_actividad_servicio, id_actividad, nombre_servicio, descripcion, costo, proveedor) FROM stdin;
\.


--
-- Data for Name: almacenes; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.almacenes (id, nombre, descripcion, ubicacion, created_at, updated_at, deleted_at) FROM stdin;
\.


--
-- Data for Name: categorias; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.categorias (id, nombre, descripcion, "tipoInsumo", "createdAt", "updatedAt", "deletedAt") FROM stdin;
\.


--
-- Data for Name: clientes; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.clientes (id, nombre, identificacion, telefono, email, direccion, notas, created_at, updated_at, deleted_at) FROM stdin;
1	__PENTEST_DELETE_ME__	PENTEST-001	\N	\N	\N	\N	2026-11-20 05:36:01.872652	2026-11-20 05:36:01.941625	2026-11-20 05:36:01.941625
2	__PENTEST2__	PENTEST-002	\N	\N	\N	\N	2026-11-20 06:00:21.189796	2026-11-20 06:00:21.258658	2026-11-20 06:00:21.258658
4	Test QA2	CC124	\N	qa@test.com	\N	\N	2026-11-20 16:05:14.031598	2026-11-20 16:05:14.031598	\N
3	Test QA	CC123	123	qa@test.com	\N	\N	2026-11-20 16:05:14.005935	2026-11-20 16:12:32.950325	2026-11-20 16:12:32.950325
\.


--
-- Data for Name: email_codes; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.email_codes (id, "usuarioId", code, tipo, "expiresAt", "usedAt", "createdAt", "updatedAt", "deletedAt", "intentosFallidos") FROM stdin;
3	1	638319	RECUPERACION	2026-11-20 11:19:58.256	\N	2026-11-20 16:04:58.262809	2026-11-20 16:04:58.262809	\N	0
4	1	107248	VERIFICACION	2026-11-20 11:19:58.291	\N	2026-11-20 16:04:58.294553	2026-11-20 16:04:58.294553	\N	0
7	1	857078	RECUPERACION	2026-11-20 12:08:02.945	\N	2026-11-20 16:53:02.951053	2026-11-20 16:53:02.951053	\N	0
6	7	983880	VERIFICACION	2026-11-20 12:08:02.896	2026-11-20 11:53:16.175	2026-11-20 16:53:02.919363	2026-11-20 16:53:16.178176	\N	1
8	9	872930	VERIFICACION	2026-11-20 12:08:02.968	\N	2026-11-20 16:53:02.97085	2026-11-20 17:00:20.233066	\N	5
9	7	277478	VERIFICACION	2026-11-20 12:19:21.07	2026-11-20 12:04:25.537	2026-11-20 17:04:21.080863	2026-11-20 17:04:25.542338	\N	0
10	7	265075	VERIFICACION	2026-11-20 12:22:44.398	2026-11-20 12:07:44.575	2026-11-20 17:07:44.403558	2026-11-20 17:07:44.577962	\N	0
11	12	244164	RECUPERACION	2026-11-20 13:41:01.604	2026-11-20 13:26:25.338	2026-11-20 18:26:01.608431	2026-11-20 18:26:25.343944	\N	0
12	14	271125	VERIFICACION	2026-11-24 11:11:32.052	\N	2026-11-24 15:56:32.056519	2026-11-24 15:58:09.03011	\N	1
13	15	703655	VERIFICACION	2026-11-24 11:28:52.176	\N	2026-11-24 16:13:52.18108	2026-11-24 16:13:52.18108	\N	0
14	16	711073	VERIFICACION	2026-11-24 11:30:33.401	\N	2026-11-24 16:15:33.403358	2026-11-24 16:15:33.403358	\N	0
15	12	380282	RECUPERACION	2026-11-24 11:50:13.891	\N	2026-11-24 16:35:13.901169	2026-11-24 16:35:13.901169	\N	0
16	17	968182	VERIFICACION	2026-11-24 11:51:33.456	2026-11-24 11:37:04.348	2026-11-24 16:36:33.458246	2026-11-24 16:37:04.354101	\N	0
17	12	603016	RECUPERACION	2026-11-25 23:28:17.485	2026-11-25 23:13:43.286	2026-11-26 04:13:17.496331	2026-11-26 04:13:43.297295	\N	0
18	12	990707	RECUPERACION	2026-11-25 23:36:14.522	2026-11-25 23:24:29.013	2026-11-26 04:21:14.532287	2026-11-26 04:24:29.019693	\N	0
19	12	617356	VERIFICACION	2026-11-25 23:43:43.785	2026-11-25 23:30:08.655	2026-11-26 04:28:43.788945	2026-11-26 04:30:08.658706	\N	0
20	12	836606	RECUPERACION	2026-11-30 08:38:11.509	\N	2026-11-30 13:23:11.514212	2026-11-30 13:23:11.514212	\N	0
21	24	275680	VERIFICACION	2026-12-04 08:15:43.271	\N	2026-12-04 13:00:43.276069	2026-12-04 13:00:43.276069	\N	0
22	25	123007	VERIFICACION	2026-12-04 08:44:49.243	\N	2026-12-04 13:29:49.248379	2026-12-04 13:29:49.248379	\N	0
23	26	108937	VERIFICACION	2026-12-04 08:46:01.016	2026-12-04 08:31:27.456	2026-12-04 13:31:01.018601	2026-12-04 13:31:27.463422	\N	0
24	27	600094	VERIFICACION	2026-12-04 08:51:12.778	\N	2026-12-04 13:36:12.780538	2026-12-04 13:36:12.780538	\N	0
25	28	557577	VERIFICACION	2026-12-04 08:52:59.364	2026-12-04 08:38:18.987	2026-12-04 13:37:59.367146	2026-12-04 13:38:18.989505	\N	0
\.


--
-- Data for Name: facturas; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.facturas (id, venta_id, numero, prefijo, fecha_emision, vencimiento, qr_url, pdf_url, created_at, updated_at, deleted_at) FROM stdin;
1	4	F-0001	\N	2026-11-19 19:00:00	\N	\N	\N	2026-11-20 16:11:38.252415	2026-11-20 16:11:38.252415	\N
\.


--
-- Data for Name: insumos; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.insumos (id, descripcion, "unidadUso", "stockUso", "costoUnitario", "almacenId", "proveedorId", "categoriaId", estado, created_at, updated_at, deleted_at, nombre) FROM stdin;
10		kg	5	10.00	\N	\N	\N	BORRADO	2026-11-20 16:05:31.992216	2026-11-20 16:05:31.992216	\N	Insumo Estado
7	Insumo de prueba	kg	27	0.00	\N	\N	\N	activo	2026-09-24 22:06:05.69365	2026-11-23 13:25:22.679702	\N	PRUEBA_EMER
\.


--
-- Data for Name: lotes_produccion; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.lotes_produccion (id, producto_agro_id, cultivo_id, lote_id, sub_lote_id, actividad_cosecha_id, calidad, cantidad_kg, stock_disponible_kg, costo_unitario_kg, costo_total, precio_sugerido_kg, created_at, updated_at, deleted_at) FROM stdin;
1	1	999	888	\N	\N	\N	100.00	91.00	500.00	50000.00	800.00	2026-11-20 16:07:12.674819	2026-11-20 16:12:13.204297	\N
\.


--
-- Data for Name: movimientos_insumos; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.movimientos_insumos (id, "insumoId", tipo, "cantidadPresentacion", "cantidadUso", "costoUnitarioPresentacion", "costoUnitarioUso", "costoTotal", "valorInventarioResultante", descripcion, "actividadId", "usuarioId", "almacenOrigenId", "almacenDestinoId", created_at, updated_at, deleted_at) FROM stdin;
1	7	salida	2	2	100	100	999999	0	qa	\N	7	\N	\N	2026-11-20 16:08:22.257214	2026-11-20 16:08:22.257214	\N
\.


--
-- Data for Name: movimientos_produccion; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.movimientos_produccion (id, lote_produccion_id, tipo, cantidad_kg, costo_unitario_kg, costo_total, venta_id, descripcion, usuario_id, fecha, created_at) FROM stdin;
1	1	SALIDA_VENTA	60.00	500.00	30000.00	4	Venta de 60kg registrada en el detalle de la venta #4	7	2026-11-20 11:07:29.548	2026-11-20 16:07:29.507986
2	1	SALIDA_VENTA	1.00	500.00	500.00	4	Venta de 1kg registrada en el detalle de la venta #4	7	2026-11-20 11:07:36.443	2026-11-20 16:07:36.429243
3	1	ENTRADA_ANULACION	60.00	500.00	30000.00	4	Reposición de stock por anulación de la venta #4	7	2026-11-20 11:07:47.627	2026-11-20 16:07:47.604397
4	1	ENTRADA_ANULACION	1.00	500.00	500.00	4	Reposición de stock por anulación de la venta #4	7	2026-11-20 11:07:47.638	2026-11-20 16:07:47.604397
5	1	AJUSTE_MANUAL_SALIDA	10.00	500.00	5000.00	\N	\N	7	2026-11-20 11:11:59.336	2026-11-20 16:11:59.302957
6	1	AJUSTE_MANUAL_ENTRADA	1.00	500.00	500.00	\N	\N	1	2026-11-20 11:12:13.211	2026-11-20 16:12:13.191912
\.


--
-- Data for Name: pagos; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.pagos (id, venta_id, metodo, monto, moneda, referencia, created_at) FROM stdin;
1	4	EFECTIVO	48000.00	COP	\N	2026-11-20 16:07:47.559317
\.


--
-- Data for Name: permisos; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.permisos (id, nombre, descripcion, estado, "createdAt", "updatedAt", "deletedAt") FROM stdin;
\.


--
-- Data for Name: productos_agro; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.productos_agro (id, nombre, unidad_base, descripcion, imagen, created_at, updated_at, deleted_at) FROM stdin;
1	Papa QA	kg	\N	\N	2026-11-20 16:07:12.652693	2026-11-20 16:07:12.652693	\N
\.


--
-- Data for Name: proveedores; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.proveedores (id, nombre, created_at, updated_at, deleted_at) FROM stdin;
\.


--
-- Data for Name: rol_permisos; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.rol_permisos (id, "rolId", "permisoId", estado, "createdAt", "updatedAt", "deletedAt") FROM stdin;
\.


--
-- Data for Name: roles; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.roles (id, nombre, descripcion, estado, "createdAt", "updatedAt", "deletedAt") FROM stdin;
1	ADMIN	Migrado desde la tabla legacy rol	ACTIVO	2026-10-19 12:59:35.010586	2026-10-19 12:59:35.010586	\N
2	USER	Migrado desde la tabla legacy rol	ACTIVO	2026-10-19 12:59:35.010586	2026-10-19 12:59:35.010586	\N
3	OPERATOR	Migrado desde la tabla legacy rol	ACTIVO	2026-10-19 12:59:35.010586	2026-10-19 12:59:35.010586	\N
\.


--
-- Data for Name: usuarios; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.usuarios (id, nombre, apellido, identificacion, "idFicha", "programaFormacionId", telefono, correo, "passwordHash", "emailVerifiedAt", estado, "lastLoginAt", "avatarUrl", "rolId", created_at, updated_at, deleted_at) FROM stdin;
26	Santiago	Zuleta Diaz	PENDIENTE	PENDIENTE	0	-	santiagozuletadiaz682@gmail.com	$2b$10$kpraKodZg7QL8q2u2Dm0ZO4kGPT7Ykd5EH/nEAcsbGWiLkDsi98nm	2026-12-04 08:31:27.474	ACTIVO	2026-12-04 08:34:12.507	\N	2	2026-12-04 13:31:00.994461	2026-12-04 13:34:12.510274	\N
17	Santiago	Zuleta Diaz	PENDIENTE	PENDIENTE	0	-	santiagozuletadiaz4@gmail.com	$2b$10$Mr3wyf.nXNnlktDgLvakCOsBMKd.ZOnpc9deuHADEk0BY6DkFn.T2	2026-11-24 11:37:04.389	ACTIVO	2026-11-24 11:37:34.579	\N	2	2026-11-24 16:36:33.435501	2026-11-24 16:37:34.582181	\N
27	Valery	Jimenez	PENDIENTE	PENDIENTE	0	-	jimenezrateagav394@gmail.com	$2b$10$Z.k8ynkrTBeLNalUsieiuOXwMh7fF9dB6hNkDwjoayn6WKdx0Jsn2	\N	ACTIVO	\N	\N	2	2026-12-04 13:36:12.75956	2026-12-04 13:36:12.75956	\N
16	Santiago	Zuleta Diaz	PENDIENTE	PENDIENTE	0	-	santaigozuletadiaz682@gmail.com	$2b$10$b4XfzNE7HPJfPJzsJ71ZV.u0NBilTNrTNARxZh5WiMddeDKww/Kd2	\N	ACTIVO	\N	\N	2	2026-11-24 16:15:33.378821	2026-12-04 16:19:47.067644	2026-12-04 16:19:47.067644
28	Valery	Jimenez	PENDIENTE	PENDIENTE	0	-	jimenezarteagav394@gmail.com	$2b$10$cDBAvwAzPOdyxaOi0lzhceH7.gYjX1n3I.1p.MwPf6hccxW4s4rVq	2026-12-04 08:38:18.996	ACTIVO	2026-12-04 08:38:50.152	\N	2	2026-12-04 13:37:59.349127	2026-12-04 13:38:50.155595	\N
15	Santiago	Zuleta Diaz	PENDIENTE	PENDIENTE	0	-	santaigozuleta682@gmail.com	$2b$10$yt6Zs7HnyulE4O5UfGuPj.rpWjwrAqIGymWs5ABnIvDeLNtbwcWrC	\N	ACTIVO	\N	\N	2	2026-11-24 16:13:52.133076	2026-12-04 16:19:50.005607	2026-12-04 16:19:50.005607
25	Santiago	Zuleta Diaz	PENDIENTE	PENDIENTE	0	-	santiagozuleta682@gmail.com	$2b$10$/DvTBX2TjYelkLiMQynI4.C0uJaNykDzfuCHVsZf3V.HvYT.jazvO	\N	ACTIVO	\N	\N	2	2026-12-04 13:29:49.178173	2026-12-04 16:20:02.718396	2026-12-04 16:20:02.718396
24	zuleta	Diaz	PENDIENTE	PENDIENTE	0	-	santiagozutadiaz4@gmail.com	$2b$10$sVcS38mWqlIKj2viOokVa.LPPS8959zQUNx0OI6dFPX/HqyrSERWC	\N	ACTIVO	\N	\N	2	2026-12-04 13:00:43.234741	2026-12-04 13:00:43.234741	\N
12	Emerson	Bolaños Ceron	PENDIENTE	PENDIENTE	0	-	emersonbolanos42@gmail.com	$2b$10$au9AjxXj9fXB7kmnJb7.7OdeMa4Ai21F9zXdEZ5uZRRbCXBkKSKeq	2026-11-25 23:30:08.666	ACTIVO	2026-12-04 11:18:38.625	\N	1	2026-11-20 18:17:28.911096	2026-12-04 16:18:38.640237	\N
1	Admin Test	Admin Test (migrado)	PENDIENTE	PENDIENTE	0	-	admin@agrosoft.com	$2b$10$A9oOX7z4AvZSZKSz6.U74eNEyxB3Q4h2bS4tYMqmbYlwgAqr2/SF2	2026-10-19 12:59:35.010586	ACTIVO	2026-11-09 11:35:28.796	\N	1	2026-10-19 12:59:35.010586	2026-12-04 16:19:06.37125	2026-12-04 16:19:06.37125
7	emerson	bolaños	PENDIENTE	PENDIENTE	0	-	emer@gmail.com	$2b$10$AeKs0iii/T9wlW.1XmG5AuToeHwe9QUvnT4nioiEBjdbFaU6W9daC	\N	ACTIVO	2026-11-23 08:16:33.689	\N	2	2026-11-20 05:16:24.599307	2026-12-04 16:19:15.196518	2026-12-04 16:19:15.196518
8	Pentest	Prueba	PENDIENTE	PENDIENTE	0	-	pentest.audit@example.com	$2b$10$wapwVFxhyhqeV4K9dtlZfeiWTwDZLjNQkgZCRznBCOvbH5Bq94s/O	\N	ACTIVO	2026-11-20 01:00:16.105	\N	2	2026-11-20 05:34:51.800396	2026-12-04 16:19:20.078762	2026-12-04 16:19:20.078762
9	Pentest2	Admin	PENDIENTE	PENDIENTE	0	-	pentest2.audit@example.com	$2b$10$wapwVFxhyhqeV4K9dtlZfeiWTwDZLjNQkgZCRznBCOvbH5Bq94s/O	\N	ACTIVO	\N	\N	2	2026-11-20 05:34:51.985071	2026-12-04 16:19:22.931209	2026-12-04 16:19:22.931209
11	QA	User	PENDIENTE	PENDIENTE	0	-	qa_upper@test.com	$2b$10$aQaKIXgGrLgdUMOdmvS11O6XQ3e4.vQABB8a6.p6Ynt03y.CQIHWW	\N	ACTIVO	\N	\N	2	2026-11-20 16:11:33.577149	2026-12-04 16:19:25.650606	2026-12-04 16:19:25.650606
13	diana	scarpeta	PENDIENTE	PENDIENTE	0	-	scarpetapenad@gmail.com	$2b$10$4iiA88AXg/IOnixC7ZYkqupGQM24WiV3xvuUMh4Rv/6z1frCO.YL6	\N	ACTIVO	2026-11-23 08:37:05.136	\N	2	2026-11-23 13:36:01.4525	2026-12-04 16:19:33.864098	2026-12-04 16:19:33.864098
14	zuleta	Diaz	PENDIENTE	PENDIENTE	0	-	santiagozuleta68@gmail.com	$2b$10$ry9iVjcWLBqF7dNwVMCcIeDRo6/aw6UIgWmMKxkyD1E62/cWpZvCm	\N	ACTIVO	2026-11-24 10:58:52.414	\N	2	2026-11-24 15:56:31.997836	2026-12-04 16:19:39.113724	2026-12-04 16:19:39.113724
\.


--
-- Data for Name: usuarios_permisos; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.usuarios_permisos (id, "usuarioId", "permisoId", estado, "createdAt", "updatedAt", "deletedAt") FROM stdin;
\.


--
-- Data for Name: ventas; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.ventas (id, cliente_id, fecha, subtotal, impuestos, descuento, total, estado, usuario_id, anulada_por_usuario_id, fecha_anulacion, created_at, updated_at) FROM stdin;
4	3	2026-11-19 19:00:00	48000.00	0.00	0.00	48000.00	ANULADA	7	7	2026-11-20 11:07:47.64	2026-11-20 16:07:20.285082	2026-11-20 16:07:47.641819
\.


--
-- Data for Name: ventas_detalles; Type: TABLE DATA; Schema: public; Owner: agrosoft
--

COPY public.ventas_detalles (id, venta_id, producto_agro_id, lote_produccion_id, cultivo_id, cantidad_kg, precio_unitario_kg, precio_total, costo_unitario_kg, costo_total, created_at) FROM stdin;
1	4	1	1	999	60.00	800.00	48000.00	500.00	30000.00	2026-11-20 16:07:29.507986
2	4	1	1	999	1.00	0.00	0.00	500.00	500.00	2026-11-20 16:07:36.429243
\.


--
-- Name: actividad_historial_id_actividad_historial_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.actividad_historial_id_actividad_historial_seq', 1, false);


--
-- Name: actividades_evidencias_id_actividad_evidencia_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.actividades_evidencias_id_actividad_evidencia_seq', 1, false);


--
-- Name: actividades_herramientas_id_actividad_herramienta_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.actividades_herramientas_id_actividad_herramienta_seq', 1, false);


--
-- Name: actividades_id_actividad_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.actividades_id_actividad_seq', 1, false);


--
-- Name: actividades_insumos_reserva_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.actividades_insumos_reserva_id_seq', 1, true);


--
-- Name: actividades_insumos_uso_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.actividades_insumos_uso_id_seq', 1, false);


--
-- Name: actividades_responsables_id_actividad_responsable_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.actividades_responsables_id_actividad_responsable_seq', 1, false);


--
-- Name: actividades_servicios_id_actividad_servicio_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.actividades_servicios_id_actividad_servicio_seq', 1, false);


--
-- Name: almacenes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.almacenes_id_seq', 1, false);


--
-- Name: categorias_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.categorias_id_seq', 1, false);


--
-- Name: clientes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.clientes_id_seq', 4, true);


--
-- Name: email_codes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.email_codes_id_seq', 25, true);


--
-- Name: facturas_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.facturas_id_seq', 1, true);


--
-- Name: insumos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.insumos_id_seq', 10, true);


--
-- Name: lotes_produccion_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.lotes_produccion_id_seq', 1, true);


--
-- Name: movimientos_insumos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.movimientos_insumos_id_seq', 1, true);


--
-- Name: movimientos_produccion_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.movimientos_produccion_id_seq', 6, true);


--
-- Name: pagos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.pagos_id_seq', 1, true);


--
-- Name: permisos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.permisos_id_seq', 4, true);


--
-- Name: productos_agro_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.productos_agro_id_seq', 1, true);


--
-- Name: proveedores_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.proveedores_id_seq', 1, false);


--
-- Name: rol_permisos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.rol_permisos_id_seq', 4, true);


--
-- Name: roles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.roles_id_seq', 3, true);


--
-- Name: usuarios_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.usuarios_id_seq', 30, true);


--
-- Name: usuarios_permisos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.usuarios_permisos_id_seq', 3, true);


--
-- Name: ventas_detalles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.ventas_detalles_id_seq', 2, true);


--
-- Name: ventas_id_seq; Type: SEQUENCE SET; Schema: public; Owner: agrosoft
--

SELECT pg_catalog.setval('public.ventas_id_seq', 4, true);


--
-- PostgreSQL database dump complete
--

\unrestrict T02AAFe0HWTCYad4e4RnucOJZsroU4BAtPA2ZR3peU0gm0yLYmfieGIetIPnzDT

