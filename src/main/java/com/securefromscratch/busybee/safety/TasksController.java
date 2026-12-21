package com.securefromscratch.busybee.safety;

import com.securefromscratch.busybee.safety.Description;
import com.securefromscratch.busybee.safety.TaskName;
import com.securefromscratch.busybee.safety.Name;
import com.securefromscratch.busybee.storage.Task;
import com.securefromscratch.busybee.storage.TasksStorage;

import io.swagger.v3.oas.annotations.media.Schema;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Transformer;
import org.owasp.safetypes.exception.TypeValidationException;
import org.owasp.safetypes.types.string.words.BoundedWord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.bind.ConstructorBinding;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
@RestController
@CrossOrigin(origins = "null")
public class TasksController {
    private static final Logger LOGGER = LoggerFactory.getLogger(TasksController.class);

    @Autowired
    private TasksStorage m_tasks;

    public record CreateTaskRequest(TaskName name, Description desc, LocalDate dueDate, LocalTime dueTime, ArrayList<Name> responsibilityOf){}
    public record CreateTaskResponse(UUID taskid) {}

    // Request: {
    //     "name": "<task name>",
    //     "desc": "<description>",
    //     "dueDate": "<date>", // or null
    //     "dueTime": "<time>", // or null
    //     "responsibilityOf": [ "<name1>", "<name2>", ... ]
    // }
    // Expected Response: { "taskid": "<uuid>" }
    @PostMapping("/create")
    public ResponseEntity<CreateTaskResponse> create(@RequestBody CreateTaskRequest request) throws IOException {
        UUID newTaskId;
        if(request.dueDate() == null)
            newTaskId = m_tasks.add(request.name().get(), request.desc().get(), request.responsibilityOf().stream().map(Name::get).toArray(String[]::new));
        else if (request.dueTime() == null)
            newTaskId = m_tasks.add(request.name().get(), request.desc().get(), request.dueDate(), request.responsibilityOf().stream().map(Name::get).toArray(String[]::new));
        else newTaskId = m_tasks.add(request.name().get(), request.desc().get(), request.dueDate(), request.dueTime(), request.responsibilityOf().stream().map(Name::get).toArray(String[]::new));
        return ResponseEntity.ok().body(new CreateTaskResponse(newTaskId));
    }
    
}

@Schema(type = "String", description = "Task Name")
class TaskName {
    private final String value;
    public static final int MIN_LENGTH = 1;
    public static final int MAX_LENGTH = 100;
    private static final String WELCOME_LIST = "1234567890abcdefghijklmnopqrstuvwzyzABCDEFGHIJKLMNOPQRSTUVWXYZ./?- ";

    @ConstructorBinding
    public TaskName(String value) throws IllegalArgumentException {
        this.value = value;
        isValid(value);
    }

    public Integer min() { return MIN_LENGTH; }

    public Integer max() { return MAX_LENGTH; }

    public static boolean isValid(String value) {
        if(value == null)
             throw new IllegalArgumentException("Task name cannot be null");
        // if(value.isBlank())
        //     throw new IllegalArgumentException("Task name cannot be blank");
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Task name length hads to be between " + MIN_LENGTH + " and " + MAX_LENGTH);
        }

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (WELCOME_LIST.indexOf(c) == -1) {
                throw new IllegalArgumentException("Task name cannot contain invalid charecters");
            }
        }
        return true;
    }

    public String get()
    {
        return value;
    }

    public String toString()
    {
        return value;
    }
}

@Schema(type = "String", description = "Name")
class Name extends BoundedWord {
    public static final int MIN_LENGTH = 1;
    public static final int MAX_LENGTH = 20;

    @ConstructorBinding
    public Name(String value) throws TypeValidationException {
        super(value);
    }

    @Override
    public Integer min() { return MIN_LENGTH; }

    @Override
    public Integer max() { return MAX_LENGTH; }
}

@Schema(type = "String", description = "Task Name")
class Description {
    private final String value;
    public static final int MIN_LENGTH = 1;
    public static final int MAX_LENGTH = 100;
    private static final String WELCOME_LIST = "1234567890abcdefghijklmnopqrstuvwzyzABCDEFGHIJKLMNOPQRSTUVWXYZ./?- ";

    @ConstructorBinding
    public Description(String value) throws IllegalArgumentException {
        this.value = value;
        isValid(value);
    }

    public Integer min() { return MIN_LENGTH; }

    public Integer max() { return MAX_LENGTH; }

    public static boolean isValid(String value) {
        if(value == null)
             throw new IllegalArgumentException("Description cannot be null");
        if(value.isBlank())
            throw new IllegalArgumentException("Description cannot be blank");
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Description length hads to be between " + MIN_LENGTH + " and " + MAX_LENGTH);
        }

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (WELCOME_LIST.indexOf(c) == -1) {
                throw new IllegalArgumentException("Description cannot contain invalid charecters");
            }
        }
        return true;
    }

    public String get()
    {
        return value;
    }

    public String toString()
    {
        return value;
    }
}