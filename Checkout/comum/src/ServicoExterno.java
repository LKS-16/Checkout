package br.edu.delivery.comum;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Cliente HTTP para falar com serviços de OUTROS grupos (ou entre os nossos).
 * Loga cada chamada (prova de integração nos logs) e converte falhas em erros amigáveis (resiliência).
 */
@Component
public class ServicoExterno {
    private static final Logger log = LoggerFactory.getLogger(ServicoExterno.class);
    private final RestClient restClient;

    public ServicoExterno() {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(3000);
        f.setReadTimeout(5000);
        this.restClient = RestClient.builder().requestFactory(f).build();
    }

    public <T> T chamar(String servico, HttpMethod metodo, String url, Object corpo, Class<T> tipo) {
        log.info("[INTEGRACAO] {} {} (servico: {})", metodo, url, servico);
        try {
            RestClient.RequestBodySpec req = restClient.method(metodo).uri(url);
            String token = tokenAtual();
            if (token != null) {
                req.header(HttpHeaders.AUTHORIZATION, token); // repassa o JWT do cliente
            }
            if (corpo != null) {
                req.contentType(MediaType.APPLICATION_JSON).body(corpo);
            }
            if (tipo == Void.class) {
                req.retrieve().toBodilessEntity();
                return null;
            }
            return req.retrieve().body(tipo);
        } catch (RestClientResponseException e) {
            HttpStatusCode st = e.getStatusCode();
            log.warn("[INTEGRACAO] {} respondeu {}", servico, st.value());
            if (st.value() == 404) {
                throw NegocioException.naoEncontrado("Recurso não encontrado no serviço '" + servico + "'");
            }
            if (st.is4xxClientError()) {
                HttpStatus s = HttpStatus.resolve(st.value());
                throw new NegocioException(s != null ? s : HttpStatus.BAD_GATEWAY,
                        "O serviço '" + servico + "' recusou a requisição (" + st.value() + ")");
            }
            throw indisponivel(servico);
        } catch (RestClientException e) {
            log.warn("[INTEGRACAO] falha ao chamar {}: {}", servico, e.getMessage());
            throw indisponivel(servico);
        }
    }

    private NegocioException indisponivel(String servico) {
        return new NegocioException(HttpStatus.SERVICE_UNAVAILABLE,
                "O serviço '" + servico + "' está indisponível no momento. Tente novamente em instantes.");
    }

    private String tokenAtual() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes s) {
            return s.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
        }
        return null;
    }
}
