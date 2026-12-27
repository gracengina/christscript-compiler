character Jesus;
location Cana;

scene MathCheck at Cana {
    Christ a: int = 2 + 3 * 4;              // 14 (mul before add)
    Christ b: int = (2 + 3) * 4;            // 20 (parentheses override)
    Christ c: int = 10 - 3 - 2;             // 5 (left-associative)
    Christ d: bool = not false and a > 10;  // true (not > relational > and)
}