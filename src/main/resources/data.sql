-- Dados iniciais para facilitar os testes
INSERT INTO cor (nome) VALUES ('Branco'), ('Preto'), ('Prata'), ('Vermelho'), ('Azul');
INSERT INTO marca (nome) VALUES ('Volkswagen'), ('Fiat'), ('Honda');
INSERT INTO modelo (descricao, categoria, potencia, tipo_combustivel, marca_id)
VALUES ('Gol 1.0', 'PEQUENO', 84, 'FLEX', 1),
       ('Toro 2.0', 'GRANDE', 170, 'DIESEL', 2),
       ('CG 160', 'MOTO', 15, 'GASOLINA', 3);
INSERT INTO cliente (nome, celular, email, data_cadastro)
VALUES ('Maria Silva', '(48) 99999-1111', 'maria@email.com', CURRENT_DATE);
INSERT INTO veiculo (placa, observacoes, modelo_id, cor_id, cliente_id)
VALUES ('ABC1D23', 'Arranhão na porta traseira', 1, 1, 1);
