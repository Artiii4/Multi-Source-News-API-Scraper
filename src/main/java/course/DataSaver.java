package course;

import java.io.IOException;

public interface DataSaver {
    void saveData(Object data, ApiClass apiClass) throws IOException;
}