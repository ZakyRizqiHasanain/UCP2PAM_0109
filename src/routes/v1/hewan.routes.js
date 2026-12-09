const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const authMiddleware = require('../../middlewares/auth.middleware');
const validate = require('../../middlewares/validate.middleware');
const { createHewan } = require('../../validations/hewan.validation');

router.use(authMiddleware);

router.get('/', hewanController.getMany);
router.get('/:id', hewanController.getOne);
router.post('/', createHewan, validate, hewanController.create);
router.put('/:id',createHewan, validate, hewanController.update);
router.delete('/:id', hewanController.remove);

module.exports = router;