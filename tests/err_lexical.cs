character Jesus;
location Cana;

scene LexTest at Cana {
    speak Jesus, "Valid quote \" and backslash \\";
    speak Jesus, "Invalid newline \n escape";
    speak Jesus, "Invalid tab \t escape";
    Christ badNum: int = 9x;
    Christ badChar: bool = !true;
    speak Jesus, "Unterminated string;
}
