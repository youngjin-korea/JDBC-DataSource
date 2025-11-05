package hello.jdbc;

import lombok.Getter;

// new 생성을 막기 위해 abstract 사용 - static 레벨은 @Getter가 만들지 못함
public abstract class ConnectionConst {
    public static final String URL = "jdbc:h2:tcp://localhost/~/test";
    public static final String USERNAME = "sa";
    public static final String PASSWORD = "";
}
