character Jesus;
location Cana;

scene MathCheck at Cana {
    Christ a: int = 2 + 3 * 4;              // 14 (mul before add)
    Christ b: int = (2 + 3) * 4;            // 20 (parentheses override)
    Christ c: int = 10 - 3 - 2;             // 5 (left-associative)
    Christ d: bool = not false and a > 10;  // true (not > relational > and)
    Christ e: bool = true or false and false;   // and before or
    Christ f: bool = 1 + 2 == 3 != false;       // arithmetic, then == and != left to right
    Christ g: int = -a * 2 + 20 / 3 / 2;        // unary minus first; / left-associative
    Christ h: int = - -5;                       // unary operators group from the right
    Christ i: bool = not not true or a != b;
    Christ j: bool = a >= 14 == b <= 20;        // relational before equality
}
