import com.parseley.Parseley;
import com.parseley.ParseleyClient;

void main() {
    final Parseley parseley = new Parseley();

    parseley.init();

    final ParseleyClient client = new ParseleyClient(parseley);

    client.run();
}