package com.minibank.transfer;

import com.minibank.common.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@WebMvcTest(TransferController.class)
public class TransferControllerTest {
   @Autowired
    MockMvc mockMvc;
   @MockitoBean TransferService transferService;

    @Test
    void returns204_whenTransferSucceeds() throws Exception{
        send("30").andExpect(status().isNoContent());
    }

    @Test
    void returns400_whenTransferIsInvalid() throws Exception {
        doThrow(new InvalidTransferException("Both accounts are same"))
                .when(transferService).transfer(any());

        send("30").andExpect(status().isBadRequest());
    }

    @Test
    void returns409_whenBalanceIsNotEnough() throws Exception{
        doThrow(new InsufficientBalanceException("Balance is not enough"))
                .when(transferService).transfer(any());
        send("30").andExpect(status().isConflict());
    }

    @Test
    void returns400_whenAmountIsNegative() throws Exception {
        send("-5").andExpect(status().isBadRequest());


        verifyNoInteractions(transferService);
    }
    private ResultActions send(String amount) throws Exception{
            return mockMvc.perform(post("/api/transfers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"fromAccountId\":1,\"toAccountId\":2,\"amount\":" + amount + "}"));
        }

}
