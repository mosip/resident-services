package io.mosip.resident.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.mosip.idrepository.core.util.EnvUtil;
import io.mosip.kernel.core.crypto.spi.CryptoCoreSpec;
import io.mosip.kernel.core.http.ResponseWrapper;
import io.mosip.resident.dto.RequestWrapper;
import io.mosip.resident.dto.ResidentCredentialRequestDto;
import io.mosip.resident.dto.ResidentCredentialResponseDto;
import io.mosip.resident.helper.ObjectStoreHelper;
import io.mosip.resident.service.OrderCardService;
import io.mosip.resident.service.ProxyIdRepoService;
import io.mosip.resident.service.ResidentVidService;
import io.mosip.resident.service.impl.IdentityServiceImpl;
import io.mosip.resident.service.impl.ResidentServiceImpl;
import io.mosip.resident.util.AuditUtil;
import io.mosip.resident.util.AvailableClaimUtility;
import io.mosip.resident.util.Utility;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestContext;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.WebApplicationContext;

import javax.crypto.SecretKey;
import java.security.PrivateKey;
import java.security.PublicKey;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Resident order card controller test class.
 *
 * @author Ritik Jain
 */
@ContextConfiguration(classes = { TestContext.class, WebApplicationContext.class })
@RunWith(SpringRunner.class)
@WebMvcTest
@Import(EnvUtil.class)
@ActiveProfiles("test")
public class OrderCardControllerTest {

    @MockBean
    private io.mosip.resident.validator.RequestValidator requestValidator;

    @MockBean
    private ProxyIdRepoService proxyIdRepoService;

    @InjectMocks
    private OrderCardController orderCardController;

    @MockBean
    private OrderCardService orderCardService;

    @MockBean
    private ResidentVidService vidService;

    @Mock
    private AuditUtil auditUtil;

    @MockBean
    @Qualifier("selfTokenRestTemplate")
    private RestTemplate residentRestTemplate;

    @MockBean
    private AuthTransactionCallbackController authTransactionCallbackController;

    @MockBean
    private DocumentController documentController;

    @MockBean
    private IdAuthController idAuthController;

    @MockBean
    private IdentityController identityController;

    @MockBean
    private ObjectStoreHelper objectStore;

    @MockBean
    private Utility utilityBean;

    @MockBean
    private CryptoCoreSpec<byte[], byte[], SecretKey, PublicKey, PrivateKey, String> encryptor;

    @MockBean
    private ResidentServiceImpl residentService;

    @Autowired
    private MockMvc mockMvc;

    private ResponseWrapper responseWrapper;

    @MockBean
    private IdentityServiceImpl identityServiceImpl;

    Gson gson = new GsonBuilder().serializeNulls().create();

    String reqJson;

    @Mock
    private AvailableClaimUtility availableClaimUtility;

    @Mock
    private Environment environment;

    @Before
    public void setUp() throws Exception {
        responseWrapper = new ResponseWrapper<>();
        responseWrapper.setVersion("v1");
        responseWrapper.setId("1");
        RequestWrapper<ResidentCredentialRequestDto> requestWrapper = new RequestWrapper();
        ResidentCredentialRequestDto residentCredentialRequestDto = new ResidentCredentialRequestDto();
        residentCredentialRequestDto.setTransactionID("1234567890");
        residentCredentialRequestDto.setIndividualId("8251649601");
        requestWrapper.setRequest(residentCredentialRequestDto);
        reqJson = gson.toJson(requestWrapper);
        MockitoAnnotations.initMocks(this);
        this.mockMvc = MockMvcBuilders.standaloneSetup(orderCardController).build();
        Mockito.doNothing().when(auditUtil).setAuditRequestDto(Mockito.any());
        Mockito.when(availableClaimUtility.getResidentIndvidualIdFromSession()).thenReturn("1234Id");
    }

    @Test
    public void testSendPhysicalCard() throws Exception {
        Mockito.when(orderCardService.sendPhysicalCard(Mockito.any()))
                .thenReturn((ResidentCredentialResponseDto) responseWrapper.getResponse());
        mockMvc.perform(MockMvcRequestBuilders.post("/sendCard").contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(reqJson.getBytes())).andExpect(status().isOk());
    }

    @Test
    public void testPhysicalCardOrder() throws Exception {
        Mockito.when(orderCardService.getRedirectUrl(Mockito.any(),Mockito.any())).thenReturn("URL");
        mockMvc.perform(MockMvcRequestBuilders.get("/physical-card/order?partnerId=mosip_partnerorg1667786709933&redirectUri=vdsvdvds")).andExpect(status().isFound());
    }

    @Test
    public void testPhysicalCardOrderRedirect() throws Exception {
        Mockito.when(environment.getProperty(Mockito.anyString())).thenReturn("https://resident.dev1.mosip.net/");
        Mockito.when(orderCardService.physicalCardOrder(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),
                Mockito.any(), Mockito.any(), Mockito.any())).thenReturn("https://resident.dev1.mosip.net/");
        mockMvc.perform(MockMvcRequestBuilders.get(
                "/physical-card/order-redirect?redirectUrl=aHR0cHM6Ly93d3cubWFkZWludGV4dC5jb20v&paymentTransactionId=12345dsvdvds&eventId=123456&residentFullAddress=fgfhfghgf")).andExpect(status().isFound());
    }

    @Test
    public void testPhysicalCardOrderRedirectFailure() throws Exception {
        Mockito.when(environment.getProperty(Mockito.anyString())).thenReturn("https://resident.dev2.mosip.net/");
        Mockito.when(orderCardService.physicalCardOrder(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),
                Mockito.any(), Mockito.any(), Mockito.any())).thenReturn("https://resident.dev1.mosip.net/");
        mockMvc.perform(MockMvcRequestBuilders.get(
                "/physical-card/order-redirect?redirectUrl=aHR0cHM6Ly93d3cubWFkZWludGV4dC5jb20v&paymentTransactionId=12345dsvdvds&eventId=123456&residentFullAddress=fgfhfghgf")).andExpect(status().isBadRequest());
    }

    @Test
    public void testPhysicalCardOrderRedirectFailureUrlEmpty() throws Exception {
        Mockito.when(environment.getProperty(Mockito.anyString())).thenReturn("https://resident.dev2.mosip.net/");
        Mockito.when(orderCardService.physicalCardOrder(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),
                Mockito.any(), Mockito.any(), Mockito.any())).thenReturn("");
        mockMvc.perform(MockMvcRequestBuilders.get(
                "/physical-card/order-redirect?redirectUrl=aHR0cHM6Ly93d3cubWFkZWludGV4dC5jb20v&paymentTransactionId=12345dsvdvds&eventId=123456&residentFullAddress=fgfhfghgf")).andExpect(status().isBadRequest());
    }

    @Test
    public void testPhysicalCardOrderRedirectFailureUrlNull() throws Exception {
        Mockito.when(environment.getProperty(Mockito.anyString())).thenReturn("https://resident.dev2.mosip.net/");
        Mockito.when(orderCardService.physicalCardOrder(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),
                Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);
        mockMvc.perform(MockMvcRequestBuilders.get(
                "/physical-card/order-redirect?redirectUrl=aHR0cHM6Ly93d3cubWFkZWludGV4dC5jb20v&paymentTransactionId=12345dsvdvds&eventId=123456&residentFullAddress=fgfhfghgf")).andExpect(status().isBadRequest());
    }

    @Test
    public void testPhysicalCardOrderRedirectFailureUrlInvalidUrl() throws Exception {
        Mockito.when(environment.getProperty(Mockito.anyString())).thenReturn("https://resident.dev2.mosip.net/");
        Mockito.when(orderCardService.physicalCardOrder(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),
                Mockito.any(), Mockito.any(), Mockito.any())).thenReturn("https://resident.dev1.mosip.net /");
        mockMvc.perform(MockMvcRequestBuilders.get(
                "/physical-card/order-redirect?redirectUrl=aHR0cHM6Ly93d3cubWFkZWludGV4dC5jb20v&paymentTransactionId=12345dsvdvds&eventId=123456&residentFullAddress=fgfhfghgf")).andExpect(status().isBadRequest());
    }

    @Test
    public void orderRedirectIsRejectedForAnotherResidentsEvent() throws Exception {
        Mockito.doThrow(new io.mosip.resident.exception.ResidentServiceCheckedException(io.mosip.resident.constant.ResidentErrorCode.EID_NOT_BELONG_TO_SESSION))
                .when(requestValidator).validateEventIdAndOwner("1234567890123456");
        assertOrderRedirectRejected("1234567890123456", io.mosip.resident.constant.ResidentErrorCode.EID_NOT_BELONG_TO_SESSION.getErrorCode());
    }

    @Test
    public void orderRedirectWithBadlyFormedEventIdGets400() throws Exception {
        Mockito.doThrow(new io.mosip.resident.exception.InvalidInputException("eventId"))
                .when(requestValidator).validateEventIdAndOwner("$@kk$");
        assertOrderRedirectRejected("$@kk$",
                io.mosip.resident.constant.ResidentErrorCode.INVALID_INPUT.getErrorCode());
    }

    @Test
    public void orderRedirectWithMissingEventIdGets400() throws Exception {
        Mockito.doThrow(new io.mosip.resident.exception.ResidentServiceException(
                io.mosip.resident.constant.ResidentErrorCode.MISSING_INPUT_PARAMETER, "eventId"))
                .when(requestValidator).validateEventIdAndOwner(null);
        assertOrderRedirectRejected(null,
                io.mosip.resident.constant.ResidentErrorCode.MISSING_INPUT_PARAMETER.getErrorCode());
    }

    @Test
    public void orderRedirectForOwnEventRedirects() throws Exception {
        Mockito.when(environment.getProperty(Mockito.anyString())).thenReturn("https://resident.dev2.mosip.net/");
        Mockito.when(orderCardService.physicalCardOrder(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),
                Mockito.any(), Mockito.any(), Mockito.any())).thenReturn("https://resident.dev2.mosip.net/");
        mockMvc.perform(MockMvcRequestBuilders.get("/physical-card/order-redirect?eventId=1234567890123456"))
                .andExpect(status().isFound());
    }

    private void assertOrderRedirectRejected(String eventId, String errorCode) throws Exception {
        io.mosip.resident.exception.ResidentServiceException e = org.junit.Assert.assertThrows(io.mosip.resident.exception.ResidentServiceException.class,
                () -> orderCardController.physicalCardOrderRedirect(null, null, eventId, null, null, null));
        org.junit.Assert.assertEquals(errorCode, e.getErrorCode());
        org.junit.Assert.assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, e.getMetadata().get(io.mosip.resident.constant.ResidentConstants.HTTP_STATUS_CODE));
        Mockito.verify(auditUtil).setAuditRequestDto(io.mosip.resident.util.AuditEnum.SEND_PHYSICAL_CARD_EXCEPTION);
        Mockito.verify(orderCardService, Mockito.never()).physicalCardOrder(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),
                Mockito.any(), Mockito.any(), Mockito.any());
    }
}