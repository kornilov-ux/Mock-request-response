package com.example.newMock.controller;

import com.example.newMock.model.ErrorDTO;
import com.example.newMock.model.RequestDTO;
import com.example.newMock.model.ResponseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@RestController
public class MainController {
    private Logger log = LoggerFactory.getLogger(MainController.class);
    ObjectMapper mapper = new ObjectMapper();

     @PostMapping(
             value = "/info/postBalances",
             produces = MediaType.APPLICATION_JSON_VALUE,
             consumes = MediaType.APPLICATION_JSON_VALUE
     )
     public ResponseEntity<?> postBalances(@RequestBody RequestDTO requestDTO) {
         try{
            String clientId = requestDTO.getClientId();
            char firstDigit = clientId.charAt(0);
            String rqUID = requestDTO.getRqUID();
            String account = requestDTO.getAccount();

            ResponseDTO responseDTO = new ResponseDTO();
            responseDTO.setRqUID(rqUID);
            responseDTO.setClientId(clientId);
            responseDTO.setAccount(account);

            BigDecimal maxLimit;
            String currency;

             if (firstDigit == '8') {
                 maxLimit = new BigDecimal("2000.00");
                 currency = "US";
             } else if (firstDigit == '9') {
                 maxLimit = new BigDecimal("1000.00");
                 currency = "EU";
             } else {
                 maxLimit = new BigDecimal("10000.00");
                 currency = "RUB";
             }

//             BigDecimal balance = maxLimit
//                     .multiply(BigDecimal.valueOf(Math.random()))
//                     .setScale(2, RoundingMode.HALF_UP);

             long maxCents = maxLimit.movePointRight(2).longValueExact();
             long cents = ThreadLocalRandom.current().nextLong(maxCents + 1);
             BigDecimal balance = BigDecimal.valueOf(cents, 2); // обратно в BigDecimal с 2 десятичными

             responseDTO.setMaxLimit(maxLimit);
             responseDTO.setBalance(balance);
             responseDTO.setCurrency(currency);

//             ResponseDTO responseDTO1 = new ResponseDTO(
//                     rqUID,
//                     clientId,
//                     account,
//                     "RUB",
//                     new BigDecimal(777),
//                     maxLimit
//             );

             log.info("********* RequestDTO ********* " +
                     mapper.writerWithDefaultPrettyPrinter().writeValueAsString(requestDTO));
             log.info("********* ResponseDTO ********* " +
                     mapper.writerWithDefaultPrettyPrinter().writeValueAsString(responseDTO));

             return ResponseEntity.ok(responseDTO);

         } catch (Exception exception) {
             ErrorDTO errorDTO = new ErrorDTO();
             errorDTO.setCode("400");
             errorDTO.setMessage("Пустой clientId");
             errorDTO.setDetails(exception.getMessage());

             return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDTO);
         }
     }
}
