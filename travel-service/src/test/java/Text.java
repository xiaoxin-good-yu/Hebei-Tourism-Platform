import jakarta.servlet.http.HttpServletRequest;
import org.mockito.Mockito;

public class Text {

    public static void main(String[] args) {
        // 使用Mockito创建HttpServletRequest的模拟对象
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getRemoteAddr()).thenReturn("192.168.1.1");

        // 调用静态方法
        String location = getLocation(request);
        System.out.println("IP: " + location);
    }

    // 改为静态方法
    private static String getLocation(HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        return request.getRemoteAddr();
    }


}
