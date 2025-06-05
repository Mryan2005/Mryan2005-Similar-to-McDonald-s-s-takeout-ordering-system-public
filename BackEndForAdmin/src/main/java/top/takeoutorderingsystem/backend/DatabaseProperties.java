package top.takeoutorderingsystem.backend;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spring.datasource")
@Data
public class DatabaseProperties {

    public String url;
    public String username;
    public String password;
    public String driverClassName;

}