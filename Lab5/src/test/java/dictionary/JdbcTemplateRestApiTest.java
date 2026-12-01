package dictionary;

import org.springframework.test.context.TestPropertySource;

 
@TestPropertySource(properties = "dictionary.dao=jdbc-template")
class JdbcTemplateRestApiTest extends RestApiTest {
}
