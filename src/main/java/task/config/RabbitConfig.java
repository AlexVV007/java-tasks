package task.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String TASK_QUEUE = "task_created_queue";
    public static final String TASK_EXCHANGE = "task_exchange";
    public static final String TASK_ROUTING_KEY = "task.created";

    // Новая очередь для просроченных задач
    public static final String OVERDUE_TASK_QUEUE = "task_overdue_queue";
    public static final String OVERDUE_TASK_ROUTING_KEY = "task.overdue";

    @Bean
    public Queue taskQueue() {
        return QueueBuilder.durable(TASK_QUEUE).build();
    }
    // для просроченных задач
    @Bean
    public Queue overdueTaskQueue() {
        return QueueBuilder.durable(OVERDUE_TASK_QUEUE).build();
    }
    @Bean
    public TopicExchange taskExchange() {
        return new TopicExchange(TASK_EXCHANGE);
    }

    @Bean
    public Binding taskBinding(Queue taskQueue, TopicExchange taskExchange) {
        return BindingBuilder.bind(taskQueue).to(taskExchange).with(TASK_ROUTING_KEY);
    }
    // для просроченных задач
    @Bean
    public Binding overdueTaskBinding(Queue overdueTaskQueue, TopicExchange taskExchange) {
        return BindingBuilder.bind(overdueTaskQueue).to(taskExchange).with(OVERDUE_TASK_ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
