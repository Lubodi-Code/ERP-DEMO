// Inicializa la base de catálogos (read model CQRS) en MongoDB
db = db.getSiblingDB('erp_catalog_db');

db.createUser({
  user: 'demo_app',
  pwd: 'secret',
  roles: [{ role: 'readWrite', db: 'erp_catalog_db' }]
});

db.catalogs.insertMany([
  {
    _id: 'cat-product-categories',
    type: 'PRODUCT_CATEGORIES',
    name: 'Categorias de producto',
    description: 'Catalogo de categorias disponibles',
    active: true,
    createdAt: new Date(),
    updatedAt: new Date(),
    items: [
      { code: 'cat-electronics', value: 'Electronica', description: 'Dispositivos electronicos', displayOrder: 1 },
      { code: 'cat-furniture',   value: 'Mobiliario',  description: 'Muebles de oficina',        displayOrder: 2 },
      { code: 'cat-office',      value: 'Oficina',     description: 'Articulos de oficina',      displayOrder: 3 }
    ]
  },
  {
    _id: 'cat-currencies',
    type: 'CURRENCIES',
    name: 'Monedas',
    description: 'Monedas soportadas',
    active: true,
    createdAt: new Date(),
    updatedAt: new Date(),
    items: [
      { code: 'USD', value: 'Dolar estadounidense', description: null, displayOrder: 1 },
      { code: 'MXN', value: 'Peso mexicano',        description: null, displayOrder: 2 },
      { code: 'EUR', value: 'Euro',                 description: null, displayOrder: 3 }
    ]
  }
]);
