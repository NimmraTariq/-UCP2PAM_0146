const HewanService = require('../services/hewan.service');

const ALLOWED_FIELDS = ['nama', 'jenis', 'tanggal_lahir', 'harga', 'status'];

const pickHewanPayload = (body) => {
  const payload = {};
  for (const field of ALLOWED_FIELDS) {
    if (Object.prototype.hasOwnProperty.call(body, field) && body[field] !== undefined) {
      payload[field] = body[field];
    }
  }
  return payload;
};

exports.getMany = async (req, res) => {
  try {
    const data = await HewanService.getAll();
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

exports.getOne = async (req, res) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    res.status(404).json({ success: false, message: err.message });
  }
};

exports.create = async (req, res) => {
  try {
    const data = await HewanService.create(pickHewanPayload(req.body));
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    res.status(400).json({ success: false, message: err.message });
  }
};

exports.update = async (req, res) => {
  try {
    const data = await HewanService.update(req.params.id, pickHewanPayload(req.body));
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    const status = err.message === 'Hewan tidak ditemukan' ? 404 : 400;
    res.status(status).json({ success: false, message: err.message });
  }
};

exports.remove = async (req, res) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    const status = err.message === 'Hewan tidak ditemukan' ? 404 : 400;
    res.status(status).json({ success: false, message: err.message });
  }
};
