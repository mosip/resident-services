package io.mosip.resident.controller;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ContextConfiguration;

import io.mosip.kernel.core.http.ResponseWrapper;
import io.mosip.resident.dto.ResponseDTO;
import io.mosip.resident.exception.ResidentServiceCheckedException;
import io.mosip.resident.service.PinUnpinStatusService;
import io.mosip.resident.util.AuditUtil;
import io.mosip.resident.validator.RequestValidator;

/**
 * This class is used to test pin or unpin status api based on event id.
 * @Author Kamesh Shekhar Prasad
 */

@RunWith(MockitoJUnitRunner.class)
@ContextConfiguration
public class PinStatusControllerTest {

    @InjectMocks
    PinStatusController pinStatusController;

    @Mock
    private AuditUtil audit;

    @Mock
    private RequestValidator requestValidator;

    @Mock
    private PinUnpinStatusService pinUnpinStatusService;

    @Mock
    private Environment env;

    @Test
    public void pinStatusControllerTest() throws ResidentServiceCheckedException{
        ResponseWrapper<ResponseDTO> responseWrapper = new ResponseWrapper<>();
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setStatus(HttpStatus.OK.toString());
        responseWrapper.setResponse(responseDTO);
        Mockito.when(pinUnpinStatusService.pinStatus(Mockito.anyString(), Mockito.anyBoolean())).thenReturn(responseWrapper);
        ResponseWrapper<ResponseDTO> resultResponseDTO = pinStatusController.pinStatus("eventId");
        assertEquals(resultResponseDTO.getResponse().getStatus(), HttpStatus.OK.toString());
    }

	@Test(expected = Exception.class)
	public void pinStatusControllerWithExceptionTest() throws ResidentServiceCheckedException {
		Mockito.when(env.getProperty(Mockito.anyString())).thenReturn("property");
		Mockito.when(pinUnpinStatusService.pinStatus(Mockito.anyString(), Mockito.anyBoolean()))
				.thenThrow(new ResidentServiceCheckedException());
		pinStatusController.pinStatus("eventId");
	}

    @Test
    public void unPinStatusControllerTest() throws ResidentServiceCheckedException{
        ResponseWrapper<ResponseDTO> responseWrapper = new ResponseWrapper<>();
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setStatus(HttpStatus.OK.toString());
        responseWrapper.setResponse(responseDTO);
        Mockito.when(pinUnpinStatusService.pinStatus(Mockito.anyString(), Mockito.anyBoolean())).thenReturn(responseWrapper);
        ResponseWrapper<ResponseDTO> responseEntity = pinStatusController.unPinStatus("eventId");
        assertEquals(responseEntity.getResponse().getStatus(), HttpStatus.OK.toString());
    }

	@Test(expected = Exception.class)
	public void unPinStatusControllerWithExceptionTest() throws ResidentServiceCheckedException {
		Mockito.when(env.getProperty(Mockito.anyString())).thenReturn("property");
		Mockito.when(pinUnpinStatusService.pinStatus(Mockito.anyString(), Mockito.anyBoolean()))
				.thenThrow(new ResidentServiceCheckedException());
		pinStatusController.unPinStatus("eventId");
	}

    @Test
    public void pinStatusIsRejectedForAnotherResidentsEvent() throws Exception {
        Mockito.when(env.getProperty(Mockito.anyString())).thenReturn("property");
        Mockito.doThrow(new io.mosip.resident.exception.ResidentServiceCheckedException(io.mosip.resident.constant.ResidentErrorCode.EID_NOT_BELONG_TO_SESSION))
                .when(requestValidator).validateEventIdAndOwner("1234567890123456");
        org.junit.Assert.assertThrows(io.mosip.resident.exception.ResidentServiceCheckedException.class,
                () -> pinStatusController.pinStatus("1234567890123456"));
        Mockito.verify(pinUnpinStatusService, Mockito.never()).pinStatus(Mockito.anyString(), Mockito.anyBoolean());
    }

    @Test
    public void unPinStatusIsRejectedForAnotherResidentsEvent() throws Exception {
        Mockito.when(env.getProperty(Mockito.anyString())).thenReturn("property");
        Mockito.doThrow(new io.mosip.resident.exception.ResidentServiceCheckedException(io.mosip.resident.constant.ResidentErrorCode.EID_NOT_BELONG_TO_SESSION))
                .when(requestValidator).validateEventIdAndOwner("1234567890123456");
        org.junit.Assert.assertThrows(io.mosip.resident.exception.ResidentServiceCheckedException.class,
                () -> pinStatusController.unPinStatus("1234567890123456"));
        Mockito.verify(pinUnpinStatusService, Mockito.never()).pinStatus(Mockito.anyString(), Mockito.anyBoolean());
    }
}
