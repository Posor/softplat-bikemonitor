package it.unipd.dei.softplat.ingestion.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Declares the exchange, the durable queue and the binding, plus a JSON message converter. */
@Configuration
public class RabbitConfig {

    @Value("${app.rabbit.exchange}") private String exchange;
    @Value("${app.rabbit.queue}") private String queue;
    @Value("${app.rabbit.routing-key}") private String routingKey;

    @Bean
    TopicExchange readingsExchange() {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    Queue readingsQueue() {
        // durable queue: messages survive a broker restart and wait if Enrichment is down
        return QueueBuilder.durable(queue).build();
    }

    @Bean
    Binding readingsBinding() {
        return BindingBuilder.bind(readingsQueue()).to(readingsExchange()).with(routingKey);
    }

    @Bean
    MessageConverter jsonMessageConverter() {
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(mapper);
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory cf, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(cf);
        template.setMessageConverter(converter);
        return template;
    }
}
