const { body, param } = require('express-validator');

const ALLOWED_STATUS = ['tersedia', 'terjual'];
const MAX_INT_32 = 2147483647;

const validateOptionalDate = body('tanggal_lahir')
  .customSanitizer((value) => (typeof value === 'string' && value.trim() === '' ? null : value))
  .optional({ values: 'null' })
  .isDate({ format: 'YYYY-MM-DD', strictMode: true, delimiters: ['-'] })
  .withMessage('Format tanggal lahir salah (gunakan YYYY-MM-DD)');

exports.hewanIdParam = [
  param('id')
    .isInt({ min: 1 })
    .withMessage('ID hewan harus berupa angka bulat positif')
    .toInt(),
];

exports.createHewan = [
  body('nama')
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi')
    .isLength({ max: 100 }).withMessage('Nama hewan maksimal 100 karakter'),
  body('jenis')
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi')
    .isLength({ max: 100 }).withMessage('Jenis hewan maksimal 100 karakter'),
  body('harga')
    .notEmpty().withMessage('Harga wajib diisi')
    .isInt({ min: 1, max: MAX_INT_32 }).withMessage('Harga harus berupa angka bulat lebih dari 0')
    .toInt(),
  validateOptionalDate,
  body('status')
    .optional()
    .trim()
    .isIn(ALLOWED_STATUS).withMessage('Status harus tersedia atau terjual'),
];

exports.updateHewan = [
  ...exports.hewanIdParam,
  body()
    .custom((value) => {
      const allowedFields = ['nama', 'jenis', 'harga', 'tanggal_lahir', 'status'];
      const hasAtLeastOneField = allowedFields.some(
        (field) => value && Object.prototype.hasOwnProperty.call(value, field)
      );
      if (!hasAtLeastOneField) {
        throw new Error('Minimal satu field harus diisi untuk memperbarui data hewan');
      }
      return true;
    }),
  body('nama')
    .optional()
    .trim()
    .notEmpty().withMessage('Nama hewan tidak boleh kosong')
    .isLength({ max: 100 }).withMessage('Nama hewan maksimal 100 karakter'),
  body('jenis')
    .optional()
    .trim()
    .notEmpty().withMessage('Jenis hewan tidak boleh kosong')
    .isLength({ max: 100 }).withMessage('Jenis hewan maksimal 100 karakter'),
  body('harga')
    .optional()
    .notEmpty().withMessage('Harga tidak boleh kosong')
    .isInt({ min: 1, max: MAX_INT_32 }).withMessage('Harga harus berupa angka bulat lebih dari 0')
    .toInt(),
  validateOptionalDate,
  body('status')
    .optional()
    .trim()
    .isIn(ALLOWED_STATUS).withMessage('Status harus tersedia atau terjual'),
];
