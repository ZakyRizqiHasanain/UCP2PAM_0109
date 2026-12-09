const { body } = require('express-validator');

exports.createHewan = [
  body('nama').trim().escape().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().escape().notEmpty().withMessage('Jenis hewan wajib diisi').matches(/^[a-zA-Z\s]+$/).withMessage('Jenis hewan hanya boleh berisi huruf dan spasi'),
  body('harga').isNumeric().withMessage('Harga harus berupa angka').custom(val => val > 0),
  body('tanggal_lahir').optional({values: 'falsy' }).isDate().withMessage('Format tanggal salah (YYYY-MM-DD)'),
];