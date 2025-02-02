package habittracker.taskservice.actuator;//package habittracker.taskservice.actuator;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
//import habittracker.taskservice.actuator.controller.ActuatorController;
//import habittracker.taskservice.actuator.dto.ServiceInfoResponse;
//import habittracker.taskservice.actuator.entity.MainInfo;
//import habittracker.taskservice.actuator.entity.Metrics;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.MediaType;
//import org.springframework.test.util.ReflectionTestUtils;
//import org.springframework.test.web.client.MockRestServiceServer;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//import org.springframework.web.client.RestTemplate;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
//import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
//import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//@ExtendWith(MockitoExtension.class)
//class ActuatorControllerTest {
//
//    @Mock
//    private RestTemplate restTemplate;
//
//    @InjectMocks
//    private ActuatorController actuatorController;
//
//    private MockMvc mockMvc;
//    private MockRestServiceServer mockServer;
//
//    @BeforeEach
//    public void setUp() {
//        mockMvc = MockMvcBuilders.standaloneSetup(actuatorController).build();
//        mockServer = MockRestServiceServer.createServer(restTemplate);
//
//        ReflectionTestUtils.setField(actuatorController, "actuatorPort", "8194");
//    }
//
//    @Test
//    void testGetActuatorInfo() throws Exception {
//        ObjectMapper objectMapper = new ObjectMapper();
//        objectMapper.registerModule(new JavaTimeModule());
//
//        MainInfo mainInfo = new MainInfo(
//                1L,
//                "task-service",
//                "my-artifact-id",
//                "2024-01-01T12:00:00Z",
//                "0.0.1-SNAPSHOT",
//                "/context",
//                List.of("dev", "prod"),
//                LocalDateTime.now()
//        );
//        Metrics metrics = new Metrics(
//                1L,
//                "120 minutes",
//                "15%",
//                "512MB",
//                "1.0.0",
//                "main",
//                "abc123def",
//                LocalDateTime.now()
//        );
//        ServiceInfoResponse mockResponse = new ServiceInfoResponse(mainInfo, metrics);
//
//        String mockResponseJson = objectMapper.writeValueAsString(mockResponse);
//
//        String mockUrl = "http://localhost:8194/actuator/info";
//        mockServer.expect(requestTo(mockUrl))
//                .andExpect(method(HttpMethod.GET))
//                .andRespond(withSuccess(mockResponseJson, MediaType.APPLICATION_JSON));
//
//        mockMvc.perform(get("/actuator/info"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.mainInfo.applicationName").value("task-service"))
//                .andExpect(jsonPath("$.mainInfo.appVersion").value("0.0.1-SNAPSHOT"));
////                .andExpect(jsonPath("$.metrics.uptime")
//                      .value(org.hamcrest.Matchers.matchesPattern("\\d+,\\d{2} minutes")));
//                              строчки нужны для более детальное информации, при необходимости можно разкомметировать
////                .andExpect(jsonPath("$.metrics.cpuUsage")
//                      .value(org.hamcrest.Matchers.matchesPattern("\\d+\\.\\d+E[-+]?\\d+")));
//
//    }
//}
