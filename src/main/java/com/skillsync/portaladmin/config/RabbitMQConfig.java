package com.skillsync.portaladmin.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${skillsync.queue.dicas}")
    private String queueName;

    @Value("${skillsync.exchange.dicas}")
    private String exchangeName;

    @Value("${skillsync.routing-key.dicas}")
    private String routingKey;

    @Bean
    public Queue dicasQueue() {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    public TopicExchange dicasExchange() {
        return new TopicExchange(exchangeName);
    }

    @Bean
    public Binding dicasBinding(Queue dicasQueue, TopicExchange dicasExchange) {
        return BindingBuilder
                .bind(dicasQueue)
                .to(dicasExchange)
                .with(routingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        return factory;
    }
}

