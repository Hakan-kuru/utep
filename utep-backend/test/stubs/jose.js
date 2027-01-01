// Jest CommonJS ortamı için: jose 6.x yalnızca ESM. firebase-admin'in jwks-rsa bağımlılığı
// jose'u yalnızca fonksiyon içinde kullanır; e2e testleri Firebase doğrulamasını sahte servisle yapar.
module.exports = {};
