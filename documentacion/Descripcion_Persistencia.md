# Descripción de la Persistencia de Datos - Proyecto Donaton

## 1. Tecnología utilizada

El proyecto utiliza **Spring Data JPA** con **Hibernate** como proveedor ORM para gestionar la persistencia de datos. En producción se conecta a **MySQL 8.0** y en entorno de pruebas utiliza **H2** en memoria.

---

## 2. Configuración de la base de datos

### MySQL (Producción / Docker)
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/donaton_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root
    password: root
  jpa:
    hibernate:
      ddl-auto: update
```

### H2 (Testing)
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
    driver-class-name: org.h2.Driver
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: create-drop
```

---

## 3. Modelo de entidades - Donation Service

### Jerarquía de herencia (SINGLE_TABLE)

```
Donation (abstract)
├── id: Long (PK, AUTO_INCREMENT)
├── description: String
├── DTYPE: String (discriminator automático de Hibernate)
│
├── IndividualDonation
│   └── citizenRut: String
│
└── CorporateDonation
    └── companyName: String
```

Hibernate genera **una sola tabla** (`donation`) con todas las columnas, usando la columna `DTYPE` para diferenciar el tipo:

```sql
CREATE TABLE donation (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    dtype      VARCHAR(31) NOT NULL,  -- 'IndividualDonation' | 'CorporateDonation'
    description VARCHAR(255),
    citizen_rut VARCHAR(255),         -- solo para INDIVIDUAL
    company_name VARCHAR(255)         -- solo para CORPORATE
);
```

### Repositorio JPA

```java
@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {
    // Spring Data JPA provee: findAll, findById, save, deleteById, etc.
}
```

---

## 4. Modelo de entidades - Logistics Service

### Entidad Inventory

```java
@Entity
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String itemName;
    private Integer quantity;
}
```

Tabla generada:

```sql
CREATE TABLE inventory (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(255),
    quantity  INT
);
```

### Repositorio JPA

```java
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    // Operaciones CRUD provistas automáticamente por Spring Data JPA
}
```

---

## 5. Estrategia de persistencia

| Aspecto | Decisión |
|---|---|
| ORM | Hibernate (vía Spring Data JPA) |
| Estrategia DDL | `ddl-auto: update` en producción (no borra datos) |
| Estrategia herencia | `SINGLE_TABLE` (una tabla por jerarquía) |
| Base de datos prod | MySQL 8.0 |
| Base de datos test | H2 en memoria |
| Transacciones | Gestionadas por Spring (`@Transactional` implícito en JpaRepository) |

---

## 6. Flujo de persistencia - Crear donación

```
Cliente HTTP
    │
    ▼
DonationController.createDonation(type, description)
    │
    ├── DonationFactory.createDonation(type)   ← Patrón Factory
    │     └── new IndividualDonation() / new CorporateDonation()
    │
    ├── donation.setDescription(description)
    │
    └── donationRepository.save(donation)      ← Persiste con JPA/Hibernate
          └── INSERT INTO donation (dtype, description, ...) VALUES (...)
```

---

## 7. Garantía de integridad

- **Transacciones**: Spring gestiona automáticamente los commits y rollbacks.
- **Validación de tipos**: El patrón Factory lanza `IllegalArgumentException` si el tipo es inválido, evitando registros corruptos.
- **H2 en tests**: Los tests unitarios no afectan la base de datos de producción.
