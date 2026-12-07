-- US-25: data e hora em que o registro foi feito (auditoria do histórico).
ALTER TABLE aplicacoes ADD COLUMN registrada_em TIMESTAMP(6);
ALTER TABLE colheitas ADD COLUMN registrada_em TIMESTAMP(6);