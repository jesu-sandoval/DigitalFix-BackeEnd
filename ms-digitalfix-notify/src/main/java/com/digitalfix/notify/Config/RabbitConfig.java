package com.digitalfix.notify.Config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // nombres de exchanges leidos desde configuracion
    @Value("${app.rabbitmq.exchanges.direct}")
    private String directExchangeName;

    @Value("${app.rabbitmq.exchanges.topic}")
    private String topicExchangeName;

    @Value("${app.rabbitmq.exchanges.dlx}")
    private String dlxExchangeName;

    // nombres de colas principales y de respaldo
    @Value("${app.rabbitmq.queues.email}")
    private String emailQueueName;

    @Value("${app.rabbitmq.queues.email-dlq}")
    private String emailDlqQueueName;

    @Value("${app.rabbitmq.queues.dispatch}")
    private String dispatchQueueName;

    @Value("${app.rabbitmq.queues.dispatch-dlq}")
    private String dispatchDlqQueueName;

    @Value("${app.rabbitmq.queues.report}")
    private String reportQueueName;

    @Value("${app.rabbitmq.queues.report-dlq}")
    private String reportDlqQueueName;

    // claves de enrutamiento para cada flujo
    @Value("${app.rabbitmq.routing-keys.email-direct}")
    private String emailDirectKey;

    @Value("${app.rabbitmq.routing-keys.email-topic}")
    private String emailTopicKey;

    @Value("${app.rabbitmq.routing-keys.email-dlq}")
    private String emailDlqKey;

    @Value("${app.rabbitmq.routing-keys.dispatch-direct}")
    private String dispatchDirectKey;

    @Value("${app.rabbitmq.routing-keys.dispatch-topic}")
    private String dispatchTopicKey;

    @Value("${app.rabbitmq.routing-keys.dispatch-dlq}")
    private String dispatchDlqKey;

    @Value("${app.rabbitmq.routing-keys.report-direct}")
    private String reportDirectKey;

    @Value("${app.rabbitmq.routing-keys.report-topic}")
    private String reportTopicKey;

    @Value("${app.rabbitmq.routing-keys.report-dlq}")
    private String reportDlqKey;

    // declaracion de exchanges principales y de mensajes rechazados
    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange(directExchangeName, true, false);
    }

    @Bean
    public TopicExchange topicExchange() {
        return new TopicExchange(topicExchangeName, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(dlxExchangeName, true, false);
    }

    // flujo de correos con su cola de respaldo
    @Bean
    public Queue emailDlqQueue() {
        return QueueBuilder.durable(emailDlqQueueName).build();
    }

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(emailQueueName)
                .withArgument("x-dead-letter-exchange", dlxExchangeName)
                .withArgument("x-dead-letter-routing-key", emailDlqKey)
                .build();
    }

    @Bean
    public Binding emailDirectBinding(Queue emailQueue, DirectExchange directExchange) {
        return BindingBuilder.bind(emailQueue).to(directExchange).with(emailDirectKey);
    }

    @Bean
    public Binding emailTopicBinding(Queue emailQueue, TopicExchange topicExchange) {
        return BindingBuilder.bind(emailQueue).to(topicExchange).with(emailTopicKey);
    }

    @Bean
    public Binding emailDlqBinding(Queue emailDlqQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(emailDlqQueue).to(deadLetterExchange).with(emailDlqKey);
    }

    //flujo de despachos a terreno con su cola de respaldo
    @Bean
    public Queue dispatchDlqQueue() {
        return QueueBuilder.durable(dispatchDlqQueueName).build();
    }

    @Bean
    public Queue dispatchQueue() {
        return QueueBuilder.durable(dispatchQueueName)
                .withArgument("x-dead-letter-exchange", dlxExchangeName)
                .withArgument("x-dead-letter-routing-key", dispatchDlqKey)
                .build();
    }

    @Bean
    public Binding dispatchDirectBinding(Queue dispatchQueue, DirectExchange directExchange) {
        return BindingBuilder.bind(dispatchQueue).to(directExchange).with(dispatchDirectKey);
    }

    @Bean
    public Binding dispatchTopicBinding(Queue dispatchQueue, TopicExchange topicExchange) {
        return BindingBuilder.bind(dispatchQueue).to(topicExchange).with(dispatchTopicKey);
    }

    @Bean
    public Binding dispatchDlqBinding(Queue dispatchDlqQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(dispatchDlqQueue).to(deadLetterExchange).with(dispatchDlqKey);
    }

// flujo de reportes pdf con su cola de respaldo
    @Bean
    public Queue reportDlqQueue() {
        return QueueBuilder.durable(reportDlqQueueName).build();
    }

    @Bean
    public Queue reportQueue() {
        return QueueBuilder.durable(reportQueueName)
                .withArgument("x-dead-letter-exchange", dlxExchangeName)
                .withArgument("x-dead-letter-routing-key", reportDlqKey)
                .build();
    }

    @Bean
    public Binding reportDirectBinding(Queue reportQueue, DirectExchange directExchange) {
        return BindingBuilder.bind(reportQueue).to(directExchange).with(reportDirectKey);
    }

    @Bean
    public Binding reportTopicBinding(Queue reportQueue, TopicExchange topicExchange) {
        return BindingBuilder.bind(reportQueue).to(topicExchange).with(reportTopicKey);
    }

    @Bean
    public Binding reportDlqBinding(Queue reportDlqQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(reportDlqQueue).to(deadLetterExchange).with(reportDlqKey);
    }

    // convertidor para serializar y deserializar mensajes en formato json
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
