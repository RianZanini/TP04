# Trabalho Prático IV

Soluções das dez questões propostas:

1. `Q1_Java` — Árvore AVL
2. `Q2_C` — Árvore Bicolor
3. `Q3_C` — Hash Direta com Reserva
4. `Q4_Java` — Hash Direta com Rehash
5. `Q5_C` — Hash Indireta com Lista Simples
6. `Q6_Java` — Árvore Binária de Árvores AVL
7. `Q7_C` — Árvore Binária de Listas
8. `Q8_Java` — Trie com Hash
9. `Q9_C` — Trie com Lista Flexível
10. `Q10_Java` — Trie com Árvore Binária

O arquivo `restaurantes.csv` fica na raiz desta pasta. Cada programa também
procura o dataset em caminhos alternativos usados nos trabalhos anteriores.

Para compilar uma questão em Java:

```powershell
cd Q1_Java
javac Restaurante_arvore_avl.java
java Restaurante_arvore_avl
```

Para compilar uma questão em C:

```powershell
cd Q2_C
gcc Restaurante_arvore_bicolor.c -std=c11 -Wall -Wextra -pedantic -o programa.exe
.\programa.exe
```
