
# Critérios de Avaliação — Tujbank

## 1. Arquitetura
- As camadas possuem responsabilidades bem definidas?
- Os controllers estão concentrados na camada HTTP?
- Os services concentram os casos de uso?
- Os repositories cuidam da persistência?
- Existem dependências desnecessárias entre camadas?

## 2. Modelagem
- As entidades representam corretamente o domínio?
- Os relacionamentos JPA fazem sentido?
- Existem regras de negócio dentro das entidades?
- Há risco de inconsistência no banco?

## 3. Segurança
- As senhas são armazenadas com hash seguro?
- As rotas estão protegidas?
- Existe autorização por usuário e recurso?
- Os dados sensíveis são protegidos?
- Há risco de acesso indevido a contas de outros clientes?

## 4. API REST
- Os endpoints seguem convenções REST?
- Os códigos HTTP são adequados?
- Os DTOs estão bem definidos?
- Existe validação de entrada?
- Os erros são padronizados?

## 5. Banco de Dados
- Existem constraints adequadas?
- Os índices são necessários e suficientes?
- As operações financeiras são transacionais?
- Há estratégia para concorrência?
- A integridade referencial está protegida?

## 6. Qualidade
- Os nomes são claros?
- Existem métodos excessivamente grandes?
- Há duplicação de código?
- As exceções são tratadas corretamente?
- Existem testes unitários e de integração?

## 7. Domínio Bancário
- Os valores monetários utilizam BigDecimal?
- As operações financeiras possuem atomicidade?
- Os lançamentos são rastreáveis?
- Existe prevenção de saldo inconsistente?
- As operações possuem regras de autorização?
