# AutoCare Pro — API (Microservicios)

Backend de la tienda **AutoCare Pro** (DSY1104 – Evaluación Parcial 3).
Tres microservicios en **Spring Boot 4 + MongoDB**, documentados con **Swagger** y protegidos con **Spring Security + JWT por roles**.

| Microservicio | Puerto | Base de datos (Mongo) | Responsabilidad |
| --- | --- | --- | --- |
| `ms-usuarios`  | 8081 | `autocare_usuarios`  | Registro, login (genera el JWT), CRUD de usuarios |
| `ms-productos` | 8082 | `autocare_productos` | Catálogo de productos (CRUD) |
| `ms-carrito`   | 8083 | `autocare_carrito`   | Carrito de cada usuario |

```
                    ┌──────────────────────────┐
                    │  Frontend React (Vite)   │  localhost:5173
                    │  guarda el token en      │
                    │  localStorage            │
                    └────┬──────────┬──────────┘
      /api/v1/auth       │          │  /api/v1/productos      /api/v1/carrito
      /api/v1/usuarios   │          │                         (Authorization: Bearer <token>)
           ┌─────────────▼──┐   ┌───▼────────────┐   ┌──────────────────┐
           │  ms-usuarios   │   │  ms-productos  │◄──│    ms-carrito    │
           │     :8081      │   │     :8082      │   │      :8083       │
           │ GENERA el JWT  │   │ VALIDA el JWT  │   │  VALIDA el JWT   │
           └───────┬────────┘   └───────┬────────┘   └────────┬─────────┘
                   │                    │   GET /productos/{id}│ (precio y stock)
          autocare_usuarios    autocare_productos     autocare_carrito
                   └──────────── MongoDB localhost:27017 ─────┘
```

---

## 1. Requisitos

- **JDK 17** o superior
- **MongoDB Community Server** corriendo en `localhost:27017` + **MongoDB Compass** para ver los datos
- IntelliJ IDEA (recomendado). Maven no hace falta instalarlo: el proyecto trae `mvnw`.

## 2. MongoDB con Compass

1. Abre Compass → **New connection** → `mongodb://localhost:27017` → **Connect**.
2. No necesitas crear nada a mano: al iniciar cada microservicio se crea su base de datos y se cargan datos de prueba:
   - `autocare_usuarios.usuarios` → un ADMIN y un CLIENTE
   - `autocare_productos.productos` → 10 productos (aceites, detailing, electricidad, accesorios)
   - `autocare_carrito.carritos` → aparece cuando alguien agrega algo al carrito
3. Si quieres recargar el catálogo inicial: borra la colección `productos` en Compass y reinicia `ms-productos`.

> Base de datos por microservicio (*database per service*): cada servicio es dueño de sus datos.
> El carrito NO lee la colección de productos directamente: le pregunta a `ms-productos` por HTTP.

## 3. Ejecutar

**IntelliJ:** abre la carpeta raíz (`File → Open`), espera que Maven descargue dependencias y ejecuta las 3 clases:
`UsuariosApplication`, `ProductosApplication`, `CarritoApplication`.

**Terminal (Windows / PowerShell), una terminal por servicio:**

```powershell
.\mvnw.cmd -pl ms-usuarios spring-boot:run
.\mvnw.cmd -pl ms-productos spring-boot:run
.\mvnw.cmd -pl ms-carrito spring-boot:run
```

Orden recomendado: usuarios → productos → carrito (el carrito necesita a productos para agregar items).

### Usuarios de prueba

| Rol | Email | Contraseña |
| --- | --- | --- |
| ADMIN   | `admin@autocare.cl`   | `Admin123!`   |
| CLIENTE | `cliente@autocare.cl` | `Cliente123!` |

## 4. Swagger

- Usuarios:  http://localhost:8081/swagger-ui.html
- Productos: http://localhost:8082/swagger-ui.html
- Carrito:   http://localhost:8083/swagger-ui.html

**Probar una ruta protegida:**
1. En Swagger de usuarios → `POST /api/v1/auth/login` → *Try it out* → ejecuta con el admin.
2. Copia el `token` de la respuesta.
3. En el Swagger donde quieras probar, pulsa **Authorize** 🔒, pega el token y confirma.
4. Ahora puedes ejecutar `POST /api/v1/productos`, `GET /api/v1/carrito`, etc.

## 5. Endpoints (versionados con `/api/v1`)

### ms-usuarios (8081)
| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| POST | `/api/v1/auth/registro` | Público | Crea un CLIENTE y devuelve token |
| POST | `/api/v1/auth/login` | Público | Devuelve token + datos del usuario |
| GET | `/api/v1/usuarios/me` | Logueado | Mi perfil (para restaurar sesión) |
| GET | `/api/v1/usuarios` | ADMIN | Listar usuarios |
| GET | `/api/v1/usuarios/{id}` | ADMIN | Ver un usuario |
| POST | `/api/v1/usuarios` | ADMIN | Crear usuario con rol |
| PUT | `/api/v1/usuarios/{id}` | ADMIN | Editar usuario |
| DELETE | `/api/v1/usuarios/{id}` | ADMIN | Eliminar (no a sí mismo) |

### ms-productos (8082)
| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| GET | `/api/v1/productos?categoria=aceites` | Público | Listar (filtro opcional) |
| GET | `/api/v1/productos/categorias` | Público | Categorías existentes |
| GET | `/api/v1/productos/{id}` | Público | Ver un producto |
| POST | `/api/v1/productos` | ADMIN | Crear |
| PUT | `/api/v1/productos/{id}` | ADMIN | Editar |
| DELETE | `/api/v1/productos/{id}` | ADMIN | Eliminar |
| PUT | `/api/v1/productos/{id}/descontar-stock` | Logueado | Descuenta stock (lo llama ms-carrito en el checkout) |

### ms-carrito (8083) — todas requieren token (CLIENTE o ADMIN)
| Método | Ruta | Body | Descripción |
| --- | --- | --- | --- |
| GET | `/api/v1/carrito` | — | Ver mi carrito con subtotales y total |
| POST | `/api/v1/carrito/items` | `{ "productoId": "...", "cantidad": 1 }` | Agregar (suma si ya existe) |
| PUT | `/api/v1/carrito/items/{productoId}` | `{ "cantidad": 3 }` | Cambiar cantidad |
| DELETE | `/api/v1/carrito/items/{productoId}` | — | Quitar un producto |
| DELETE | `/api/v1/carrito` | — | Vaciar carrito |
| POST | `/api/v1/carrito/checkout` | — | Confirma la compra: valida stock, lo descuenta en ms-productos y vacía el carrito |

### Formato de errores (igual en los 3 servicios)
```json
{ "status": 400, "error": "Datos inválidos", "campos": { "email": "El email no es válido" } }
```
`400` datos inválidos / sin stock · `401` sin token o token inválido · `403` rol sin permiso · `404` no existe · `409` email repetido · `503` ms-productos apagado.

## 6. Seguridad: cómo funciona el JWT

1. El usuario hace login en `ms-usuarios`. Se compara la contraseña con el **hash BCrypt** guardado (nunca se guarda en texto plano).
2. `ms-usuarios` genera un **JWT firmado** (HMAC-SHA) con: `sub` (email), `id`, `nombre`, `rol` y `exp` (2 horas).
3. El frontend guarda el token y lo envía en cada petición: `Authorization: Bearer <token>`.
4. En cada microservicio, `JwtFilter` valida la firma y la expiración con la **misma clave secreta** (`jwt.secret`) y registra el rol (`ROLE_ADMIN` / `ROLE_CLIENTE`) en Spring Security. Por eso productos y carrito no necesitan llamar a usuarios para saber quién eres.
5. `SecurityConfig` de cada servicio decide qué rutas son públicas, cuáles requieren login y cuáles solo ADMIN.
6. La API es **stateless**: el servidor no guarda sesiones; todo viaja en el token.

> Si cambias `jwt.secret`, cámbiala en los **3** `application.properties`.

## 7. Lógica de negocio destacada

- **Registro:** siempre crea rol CLIENTE; email normalizado (minúsculas, sin espacios) y único; contraseña de 8+ caracteres con una mayúscula y un número (misma regla que el frontend).
- **Admin:** no puede eliminar su propia cuenta.
- **Productos:** la imagen debe ser una URL `http(s)://` (ya no se usan imágenes locales en el frontend); el precio de oferta, si existe, debe ser menor que el precio normal; el stock nunca queda negativo (409).
- **Carrito:** un carrito por usuario (sacado del token, no de la URL → nadie ve el carrito de otro); agregar un producto repetido suma cantidades; nunca supera el stock; **el precio lo pone el backend** consultando a `ms-productos` (el cliente no puede manipularlo; si hay oferta se cobra la oferta); los totales se calculan al responder.
- **Checkout:** primero revisa el stock de TODOS los productos y recién después descuenta; si a uno le falta stock, no se descuenta nada.

## 8. Pruebas unitarias

JUnit 5 + Mockito (no necesitan Mongo encendido, el repositorio se simula):

```powershell
.\mvnw.cmd test
```

- `AuthServiceTest` — registro como CLIENTE, email repetido → 409, clave incorrecta → 401, token con rol.
- `ProductoServiceTest` — 404 si no existe, normalización de categoría, filtro por categoría.
- `CarritoServiceTest` — cálculo de totales, suma de cantidades, control de stock, 404 al quitar.

## 9. Conectar el frontend (React + Vite)

**`vite.config.js`** — el proxy envía cada ruta a su microservicio (así no hay problemas de CORS):

```js
server: {
  proxy: {
    '/api/v1/auth':      'http://localhost:8081',
    '/api/v1/usuarios':  'http://localhost:8081',
    '/api/v1/productos': 'http://localhost:8082',
    '/api/v1/carrito':   'http://localhost:8083',
  },
},
```

**Llamada con token** (ejemplo):

```js
const token = localStorage.getItem('token');
const res = await fetch('/api/v1/carrito/items', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
  body: JSON.stringify({ productoId, cantidad: 1 }),
});
```

**Imágenes:** borra la carpeta de imágenes del frontend y usa directamente la URL que entrega la API:
`<img src={producto.imagen} alt={producto.nombre} />`.
Las URLs iniciales son de relleno (`placehold.co`); cámbialas por fotos reales editando el campo `imagen` en Compass o desde el panel admin (`PUT /api/v1/productos/{id}`).

## 10. Estructura de cada microservicio

```
controller/   → rutas HTTP + anotaciones Swagger
service/      → lógica de negocio
repository/   → acceso a MongoDB (Spring Data)
model/        → documentos de Mongo
dto/          → lo que entra (Request, con validaciones) y sale (Response) de la API
security/     → JwtUtil, JwtFilter, SecurityConfig
exception/    → GlobalExceptionHandler (errores en JSON)
config/       → DataLoader (datos iniciales)
client/       → (solo carrito) ProductoClient: llamada HTTP a ms-productos
```
