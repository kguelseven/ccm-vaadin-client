package org.korhan.ccm.view;

import org.korhan.ccm.api.CcmApiClient;
import org.korhan.ccm.model.AttachmentResponse;
import org.korhan.ccm.model.CaseNoteRequest;
import org.korhan.ccm.model.CaseNoteResponse;
import org.korhan.ccm.model.CasePriority;
import org.korhan.ccm.model.CaseRequest;
import org.korhan.ccm.model.CaseResponse;
import org.korhan.ccm.model.CaseStatus;
import org.korhan.ccm.model.TagDto;
import org.korhan.ccm.model.TaskPriority;
import org.korhan.ccm.model.TaskRequest;
import org.korhan.ccm.model.TaskResponse;
import org.korhan.ccm.model.TaskStatus;
import org.korhan.ccm.session.SessionUtils;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import org.springframework.web.client.RestClientResponseException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Cases | CCM")
public class CasesView extends VerticalLayout implements BeforeEnterObserver {
    private final CcmApiClient apiClient;

    private final Grid<CaseResponse> caseGrid = new Grid<>(CaseResponse.class, false);
    private CaseResponse selectedCase;

    private final ComboBox<CaseStatus> filterStatus = new ComboBox<>("Status");
    private final ComboBox<CasePriority> filterPriority = new ComboBox<>("Priority");
    private final TextField filterAssigneeId = new TextField("Assignee ID");
    private final TextField filterCustomerId = new TextField("Customer ID");
    private final TextField filterTags = new TextField("Tags (comma separated)");
    private final TextField filterDateFrom = new TextField("Date From (ISO 8601)");
    private final TextField filterDateTo = new TextField("Date To (ISO 8601)");

    private final TextField title = new TextField("Title");
    private final TextArea description = new TextArea("Description");
    private final ComboBox<CaseStatus> status = new ComboBox<>("Status");
    private final ComboBox<CasePriority> priority = new ComboBox<>("Priority");
    private final TextField customerId = new TextField("Customer ID");
    private final TextField assignedToUserId = new TextField("Assignee ID");

    private final ComboBox<CaseStatus> statusChange = new ComboBox<>("Change status");
    private final TextField assignUserId = new TextField("Assign user ID");

    private final Grid<TaskResponse> taskGrid = new Grid<>(TaskResponse.class, false);
    private TaskResponse selectedTask;
    private final TextField taskTitle = new TextField("Title");
    private final TextArea taskDescription = new TextArea("Description");
    private final ComboBox<TaskStatus> taskStatus = new ComboBox<>("Status");
    private final ComboBox<TaskPriority> taskPriority = new ComboBox<>("Priority");
    private final TextField taskAssignedTo = new TextField("Assignee ID");
    private final TextField taskDueDate = new TextField("Due Date (ISO 8601)");
    private final ComboBox<TaskStatus> taskStatusChange = new ComboBox<>("Change status");
    private final TextField taskAssignUserId = new TextField("Assign user ID");

    private final Grid<TagDto> tagGrid = new Grid<>(TagDto.class, false);
    private TagDto selectedTag;
    private final TextField tagName = new TextField("Tag name");

    private final Grid<CaseNoteResponse> noteGrid = new Grid<>(CaseNoteResponse.class, false);
    private CaseNoteResponse selectedNote;
    private final TextArea noteContent = new TextArea("Note content");
    private final Checkbox noteInternal = new Checkbox("Internal");

    private final Grid<AttachmentResponse> attachmentGrid = new Grid<>(AttachmentResponse.class, false);
    private AttachmentResponse selectedAttachment;
    private final MemoryBuffer attachmentBuffer = new MemoryBuffer();

    private final VerticalLayout detailLayout = new VerticalLayout();

    public CasesView(CcmApiClient apiClient) {
        this.apiClient = apiClient;

        setSizeFull();
        add(buildContent());
        refreshCases();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SessionUtils.isAuthenticated()) {
            event.rerouteTo(LoginView.class);
        }
    }

    private Component buildContent() {
        SplitLayout splitLayout = new SplitLayout(buildCaseList(), buildDetailPane());
        splitLayout.setSizeFull();
        splitLayout.setSplitterPosition(45);
        return splitLayout;
    }

    private Component buildCaseList() {
        filterStatus.setItems(CaseStatus.values());
        filterPriority.setItems(CasePriority.values());

        Button applyFilters = new Button("Apply Filters", event -> refreshCases());
        applyFilters.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button clearFilters = new Button("Clear", event -> clearFilters());

        HorizontalLayout filterRow1 = new HorizontalLayout(filterStatus, filterPriority, filterAssigneeId, filterCustomerId);
        HorizontalLayout filterRow2 = new HorizontalLayout(filterTags, filterDateFrom, filterDateTo, applyFilters, clearFilters);
        filterRow1.setWidthFull();
        filterRow2.setWidthFull();

        caseGrid.addColumn(CaseResponse::getId).setHeader("ID").setAutoWidth(true);
        caseGrid.addColumn(CaseResponse::getTitle).setHeader("Title").setFlexGrow(1);
        caseGrid.addColumn(CaseResponse::getStatus).setHeader("Status");
        caseGrid.addColumn(CaseResponse::getPriority).setHeader("Priority");
        caseGrid.addColumn(CaseResponse::getCustomerId).setHeader("Customer");
        caseGrid.addColumn(CaseResponse::getAssignedToUserId).setHeader("Assignee");
        caseGrid.addColumn(CaseResponse::getCreatedAt).setHeader("Created");

        caseGrid.asSingleSelect().addValueChangeListener(event -> {
            selectedCase = event.getValue();
            loadCaseDetails();
        });

        VerticalLayout layout = new VerticalLayout(new H2("Cases"), filterRow1, filterRow2, caseGrid);
        layout.setSizeFull();
        layout.setFlexGrow(1, caseGrid);
        return layout;
    }

    private Component buildDetailPane() {
        detailLayout.setSizeFull();
        detailLayout.add(new H2("Case Detail"));
        detailLayout.add(buildCaseForm());
        detailLayout.add(buildNestedTabs());
        return detailLayout;
    }

    private Component buildCaseForm() {
        title.setWidthFull();
        description.setWidthFull();
        description.setHeight("120px");

        status.setItems(CaseStatus.values());
        priority.setItems(CasePriority.values());
        statusChange.setItems(CaseStatus.values());

        Button create = new Button("Create Case", event -> createCase());
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button update = new Button("Update Case", event -> updateCase());
        Button delete = new Button("Delete Case", event -> deleteCase());
        Button changeStatus = new Button("Change Status", event -> changeCaseStatus());
        Button assign = new Button("Assign", event -> assignCase());

        HorizontalLayout row1 = new HorizontalLayout(create, update, delete);
        HorizontalLayout row2 = new HorizontalLayout(statusChange, changeStatus, assignUserId, assign);

        FormLayout form = new FormLayout();
        form.add(title, description, status, priority, customerId, assignedToUserId);
        form.setColspan(description, 2);

        VerticalLayout layout = new VerticalLayout(form, row1, row2);
        layout.setPadding(false);
        return layout;
    }

    private Component buildNestedTabs() {
        Tab tasksTab = new Tab("Tasks");
        Tab tagsTab = new Tab("Tags");
        Tab notesTab = new Tab("Notes");
        Tab attachmentsTab = new Tab("Attachments");

        Div tasksPage = new Div(buildTasksSection());
        Div tagsPage = new Div(buildTagsSection());
        Div notesPage = new Div(buildNotesSection());
        Div attachmentsPage = new Div(buildAttachmentsSection());

        List<Div> pages = List.of(tasksPage, tagsPage, notesPage, attachmentsPage);
        pages.forEach(page -> page.setVisible(false));
        tasksPage.setVisible(true);

        Tabs tabs = new Tabs(tasksTab, tagsTab, notesTab, attachmentsTab);
        tabs.addSelectedChangeListener(event -> {
            pages.forEach(page -> page.setVisible(false));
            if (event.getSelectedTab().equals(tasksTab)) {
                tasksPage.setVisible(true);
            } else if (event.getSelectedTab().equals(tagsTab)) {
                tagsPage.setVisible(true);
            } else if (event.getSelectedTab().equals(notesTab)) {
                notesPage.setVisible(true);
            } else {
                attachmentsPage.setVisible(true);
            }
        });

        VerticalLayout layout = new VerticalLayout(tabs, tasksPage, tagsPage, notesPage, attachmentsPage);
        layout.setSizeFull();
        layout.setPadding(false);
        return layout;
    }

    private Component buildTasksSection() {
        taskStatus.setItems(TaskStatus.values());
        taskPriority.setItems(TaskPriority.values());
        taskStatusChange.setItems(TaskStatus.values());

        taskTitle.setWidthFull();
        taskDescription.setWidthFull();
        taskDescription.setHeight("100px");

        taskGrid.addColumn(TaskResponse::getId).setHeader("ID").setAutoWidth(true);
        taskGrid.addColumn(TaskResponse::getTitle).setHeader("Title").setFlexGrow(1);
        taskGrid.addColumn(TaskResponse::getStatus).setHeader("Status");
        taskGrid.addColumn(TaskResponse::getPriority).setHeader("Priority");
        taskGrid.addColumn(TaskResponse::getAssignedToUserId).setHeader("Assignee");
        taskGrid.addColumn(TaskResponse::getDueDate).setHeader("Due");

        taskGrid.asSingleSelect().addValueChangeListener(event -> {
            selectedTask = event.getValue();
            if (selectedTask != null) {
                taskTitle.setValue(safeValue(selectedTask.getTitle()));
                taskDescription.setValue(safeValue(selectedTask.getDescription()));
                taskStatus.setValue(selectedTask.getStatus());
                taskPriority.setValue(selectedTask.getPriority());
                taskAssignedTo.setValue(valueOrEmpty(selectedTask.getAssignedToUserId()));
                taskDueDate.setValue(safeValue(selectedTask.getDueDate()));
            }
        });

        Button create = new Button("Create Task", event -> createTask());
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button update = new Button("Update Task", event -> updateTask());
        Button delete = new Button("Delete Task", event -> deleteTask());
        Button changeStatus = new Button("Change Status", event -> changeTaskStatus());
        Button assign = new Button("Assign", event -> assignTask());

        FormLayout form = new FormLayout();
        form.add(taskTitle, taskDescription, taskStatus, taskPriority, taskAssignedTo, taskDueDate);
        form.setColspan(taskDescription, 2);

        HorizontalLayout actions = new HorizontalLayout(create, update, delete);
        HorizontalLayout secondary = new HorizontalLayout(taskStatusChange, changeStatus, taskAssignUserId, assign);

        VerticalLayout layout = new VerticalLayout(form, actions, secondary, taskGrid);
        layout.setPadding(false);
        layout.setSizeFull();
        layout.setFlexGrow(1, taskGrid);
        return layout;
    }

    private Component buildTagsSection() {
        tagGrid.addColumn(TagDto::getId).setHeader("ID").setAutoWidth(true);
        tagGrid.addColumn(TagDto::getName).setHeader("Name").setFlexGrow(1);
        tagGrid.addColumn(TagDto::getCreatedAt).setHeader("Created");
        tagGrid.addColumn(TagDto::getCreatedBy).setHeader("Created By");

        tagGrid.asSingleSelect().addValueChangeListener(event -> selectedTag = event.getValue());

        Button addTag = new Button("Add Tag", event -> addTag());
        addTag.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button removeTag = new Button("Remove Tag", event -> removeTag());

        HorizontalLayout actions = new HorizontalLayout(tagName, addTag, removeTag);

        VerticalLayout layout = new VerticalLayout(actions, tagGrid);
        layout.setPadding(false);
        layout.setSizeFull();
        layout.setFlexGrow(1, tagGrid);
        return layout;
    }

    private Component buildNotesSection() {
        noteContent.setWidthFull();
        noteContent.setHeight("120px");

        noteGrid.addColumn(CaseNoteResponse::getId).setHeader("ID").setAutoWidth(true);
        noteGrid.addColumn(CaseNoteResponse::getContent).setHeader("Content").setFlexGrow(1);
        noteGrid.addColumn(CaseNoteResponse::getIsInternal).setHeader("Internal");
        noteGrid.addColumn(CaseNoteResponse::getCreatedAt).setHeader("Created");
        noteGrid.addColumn(CaseNoteResponse::getCreatedBy).setHeader("Created By");

        noteGrid.asSingleSelect().addValueChangeListener(event -> selectedNote = event.getValue());

        Button addNote = new Button("Add Note", event -> addNote());
        addNote.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button deleteNote = new Button("Delete Note", event -> deleteNote());

        HorizontalLayout actions = new HorizontalLayout(addNote, deleteNote);

        VerticalLayout layout = new VerticalLayout(noteContent, noteInternal, actions, noteGrid);
        layout.setPadding(false);
        layout.setSizeFull();
        layout.setFlexGrow(1, noteGrid);
        return layout;
    }

    private Component buildAttachmentsSection() {
        attachmentGrid.addColumn(AttachmentResponse::getId).setHeader("ID").setAutoWidth(true);
        attachmentGrid.addColumn(AttachmentResponse::getOriginalFileName).setHeader("File").setFlexGrow(1);
        attachmentGrid.addColumn(AttachmentResponse::getMimeType).setHeader("Type");
        attachmentGrid.addColumn(AttachmentResponse::getFileSize).setHeader("Size");
        attachmentGrid.addColumn(AttachmentResponse::getCreatedAt).setHeader("Uploaded");
        attachmentGrid.addComponentColumn(attachment -> buildDownloadLink(attachment)).setHeader("Download");

        attachmentGrid.asSingleSelect().addValueChangeListener(event -> selectedAttachment = event.getValue());

        Upload upload = new Upload(attachmentBuffer);
        upload.addSucceededListener(event -> uploadAttachment(event.getFileName(), event.getMIMEType()));

        Button deleteAttachment = new Button("Delete Attachment", event -> deleteAttachment());

        VerticalLayout layout = new VerticalLayout(upload, deleteAttachment, attachmentGrid);
        layout.setPadding(false);
        layout.setSizeFull();
        layout.setFlexGrow(1, attachmentGrid);
        return layout;
    }

    private void refreshCases() {
        try {
            List<String> tags = parseTags(filterTags.getValue());
            CaseStatus statusValue = filterStatus.getValue();
            CasePriority priorityValue = filterPriority.getValue();
            Long assignee = parseLong(filterAssigneeId.getValue());
            Long customer = parseLong(filterCustomerId.getValue());
            List<CaseResponse> cases = apiClient.getCases(statusValue, priorityValue, assignee, customer, tags,
                    filterDateFrom.getValue(), filterDateTo.getValue());
            caseGrid.setItems(cases);
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to load cases");
        }
    }

    private void clearFilters() {
        filterStatus.clear();
        filterPriority.clear();
        filterAssigneeId.clear();
        filterCustomerId.clear();
        filterTags.clear();
        filterDateFrom.clear();
        filterDateTo.clear();
        refreshCases();
    }

    private void loadCaseDetails() {
        if (selectedCase == null) {
            clearCaseForm();
            selectedTask = null;
            selectedTag = null;
            selectedNote = null;
            selectedAttachment = null;
            taskGrid.setItems(List.of());
            tagGrid.setItems(List.of());
            noteGrid.setItems(List.of());
            attachmentGrid.setItems(List.of());
            return;
        }
        title.setValue(safeValue(selectedCase.getTitle()));
        description.setValue(safeValue(selectedCase.getDescription()));
        status.setValue(selectedCase.getStatus());
        priority.setValue(selectedCase.getPriority());
        customerId.setValue(valueOrEmpty(selectedCase.getCustomerId()));
        assignedToUserId.setValue(valueOrEmpty(selectedCase.getAssignedToUserId()));
        statusChange.setValue(selectedCase.getStatus());
        assignUserId.clear();

        refreshTasks();
        refreshTags();
        refreshNotes();
        refreshAttachments();
    }

    private void clearCaseForm() {
        title.clear();
        description.clear();
        status.clear();
        priority.clear();
        customerId.clear();
        assignedToUserId.clear();
        statusChange.clear();
        assignUserId.clear();
    }

    private void createCase() {
        try {
            CaseRequest request = buildCaseRequest();
            CaseResponse response = apiClient.createCase(request);
            Notification.show("Case created");
            refreshCases();
            selectedCase = response;
            loadCaseDetails();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (IllegalArgumentException ex) {
            Notification.show(ex.getMessage());
        } catch (Exception ex) {
            Notification.show("Failed to create case");
        }
    }

    private void updateCase() {
        if (selectedCase == null) {
            Notification.show("Select a case first");
            return;
        }
        try {
            CaseRequest request = buildCaseRequest();
            CaseResponse response = apiClient.updateCase(selectedCase.getId(), request);
            selectedCase = response;
            Notification.show("Case updated");
            refreshCases();
            loadCaseDetails();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (IllegalArgumentException ex) {
            Notification.show(ex.getMessage());
        } catch (Exception ex) {
            Notification.show("Failed to update case");
        }
    }

    private void deleteCase() {
        if (selectedCase == null) {
            Notification.show("Select a case first");
            return;
        }
        try {
            apiClient.deleteCase(selectedCase.getId());
            Notification.show("Case deleted");
            selectedCase = null;
            refreshCases();
            loadCaseDetails();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to delete case");
        }
    }

    private void changeCaseStatus() {
        if (selectedCase == null) {
            Notification.show("Select a case first");
            return;
        }
        if (statusChange.getValue() == null) {
            Notification.show("Select a status");
            return;
        }
        try {
            CaseResponse response = apiClient.changeCaseStatus(selectedCase.getId(), statusChange.getValue());
            selectedCase = response;
            Notification.show("Status changed");
            refreshCases();
            loadCaseDetails();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to change status");
        }
    }

    private void assignCase() {
        if (selectedCase == null) {
            Notification.show("Select a case first");
            return;
        }
        Long userId = parseLong(assignUserId.getValue());
        if (userId == null) {
            Notification.show("Enter a user ID");
            return;
        }
        try {
            CaseResponse response = apiClient.assignCase(selectedCase.getId(), userId);
            selectedCase = response;
            Notification.show("Case assigned");
            refreshCases();
            loadCaseDetails();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to assign case");
        }
    }

    private void refreshTasks() {
        if (selectedCase == null) {
            taskGrid.setItems(List.of());
            return;
        }
        try {
            taskGrid.setItems(apiClient.getTasks(selectedCase.getId()));
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to load tasks");
        }
    }

    private void createTask() {
        if (selectedCase == null) {
            Notification.show("Select a case first");
            return;
        }
        try {
            TaskRequest request = buildTaskRequest();
            apiClient.createTask(selectedCase.getId(), request);
            Notification.show("Task created");
            refreshTasks();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (IllegalArgumentException ex) {
            Notification.show(ex.getMessage());
        } catch (Exception ex) {
            Notification.show("Failed to create task");
        }
    }

    private void updateTask() {
        if (selectedTask == null) {
            Notification.show("Select a task first");
            return;
        }
        try {
            TaskRequest request = buildTaskRequest();
            apiClient.updateTask(selectedTask.getId(), request);
            Notification.show("Task updated");
            refreshTasks();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (IllegalArgumentException ex) {
            Notification.show(ex.getMessage());
        } catch (Exception ex) {
            Notification.show("Failed to update task");
        }
    }

    private void deleteTask() {
        if (selectedTask == null) {
            Notification.show("Select a task first");
            return;
        }
        try {
            apiClient.deleteTask(selectedTask.getId());
            Notification.show("Task deleted");
            refreshTasks();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to delete task");
        }
    }

    private void changeTaskStatus() {
        if (selectedTask == null) {
            Notification.show("Select a task first");
            return;
        }
        if (taskStatusChange.getValue() == null) {
            Notification.show("Select a status");
            return;
        }
        try {
            apiClient.changeTaskStatus(selectedTask.getId(), taskStatusChange.getValue());
            Notification.show("Task status updated");
            refreshTasks();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to change task status");
        }
    }

    private void assignTask() {
        if (selectedTask == null) {
            Notification.show("Select a task first");
            return;
        }
        Long userId = parseLong(taskAssignUserId.getValue());
        if (userId == null) {
            Notification.show("Enter a user ID");
            return;
        }
        try {
            apiClient.assignTask(selectedTask.getId(), userId);
            Notification.show("Task assigned");
            refreshTasks();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to assign task");
        }
    }

    private void refreshTags() {
        if (selectedCase == null) {
            tagGrid.setItems(List.of());
            return;
        }
        try {
            tagGrid.setItems(apiClient.getCaseTags(selectedCase.getId()));
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to load tags");
        }
    }

    private void addTag() {
        if (selectedCase == null) {
            Notification.show("Select a case first");
            return;
        }
        if (tagName.getValue() == null || tagName.getValue().isBlank()) {
            Notification.show("Enter a tag name");
            return;
        }
        TagDto request = new TagDto();
        request.setName(tagName.getValue().trim());
        try {
            apiClient.addTag(selectedCase.getId(), request);
            Notification.show("Tag added");
            tagName.clear();
            refreshTags();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to add tag");
        }
    }

    private void removeTag() {
        if (selectedCase == null || selectedTag == null) {
            Notification.show("Select a tag first");
            return;
        }
        try {
            apiClient.removeTag(selectedCase.getId(), selectedTag.getId());
            Notification.show("Tag removed");
            refreshTags();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to remove tag");
        }
    }

    private void refreshNotes() {
        if (selectedCase == null) {
            noteGrid.setItems(List.of());
            return;
        }
        try {
            noteGrid.setItems(apiClient.getNotes(selectedCase.getId()));
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to load notes");
        }
    }

    private void addNote() {
        if (selectedCase == null) {
            Notification.show("Select a case first");
            return;
        }
        if (noteContent.getValue() == null || noteContent.getValue().isBlank()) {
            Notification.show("Enter note content");
            return;
        }
        CaseNoteRequest request = new CaseNoteRequest();
        request.setContent(noteContent.getValue());
        request.setIsInternal(noteInternal.getValue());
        try {
            apiClient.addNote(selectedCase.getId(), request);
            Notification.show("Note added");
            noteContent.clear();
            noteInternal.clear();
            refreshNotes();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to add note");
        }
    }

    private void deleteNote() {
        if (selectedNote == null) {
            Notification.show("Select a note first");
            return;
        }
        try {
            apiClient.deleteNote(selectedNote.getId());
            Notification.show("Note deleted");
            refreshNotes();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to delete note");
        }
    }

    private void refreshAttachments() {
        if (selectedCase == null) {
            attachmentGrid.setItems(List.of());
            return;
        }
        try {
            attachmentGrid.setItems(apiClient.getAttachments(selectedCase.getId()));
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to load attachments");
        }
    }

    private void uploadAttachment(String filename, String mimeType) {
        if (selectedCase == null) {
            Notification.show("Select a case first");
            return;
        }
        try (InputStream inputStream = attachmentBuffer.getInputStream()) {
            byte[] data = inputStream.readAllBytes();
            apiClient.uploadAttachment(selectedCase.getId(), filename, mimeType, data);
            Notification.show("Attachment uploaded");
            refreshAttachments();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (IOException ex) {
            Notification.show("Failed to read upload");
        } catch (Exception ex) {
            Notification.show("Failed to upload attachment");
        }
    }

    private void deleteAttachment() {
        if (selectedAttachment == null) {
            Notification.show("Select an attachment first");
            return;
        }
        try {
            apiClient.deleteAttachment(selectedAttachment.getId());
            Notification.show("Attachment deleted");
            refreshAttachments();
        } catch (RestClientResponseException ex) {
            handleApiError(ex);
        } catch (Exception ex) {
            Notification.show("Failed to delete attachment");
        }
    }

    private Component buildDownloadLink(AttachmentResponse attachment) {
        String filename = attachment.getOriginalFileName() == null ? "attachment" : attachment.getOriginalFileName();
        StreamResource resource = new StreamResource(filename, () -> {
            CcmApiClient.DownloadedAttachment download = apiClient.downloadAttachment(attachment.getId());
            return new ByteArrayInputStream(download.getData());
        });
        resource.setContentType("application/octet-stream");
        com.vaadin.flow.component.html.Anchor anchor = new com.vaadin.flow.component.html.Anchor(resource, "Download");
        anchor.getElement().setAttribute("download", true);
        return anchor;
    }

    private CaseRequest buildCaseRequest() {
        if (title.getValue() == null || title.getValue().isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (priority.getValue() == null) {
            throw new IllegalArgumentException("Priority is required");
        }
        Long customerValue = parseLong(customerId.getValue());
        if (customerValue == null) {
            throw new IllegalArgumentException("Customer ID is required");
        }

        CaseRequest request = new CaseRequest();
        request.setTitle(title.getValue());
        request.setDescription(description.getValue());
        request.setStatus(status.getValue());
        request.setPriority(priority.getValue());
        request.setCustomerId(customerValue);
        request.setAssignedToUserId(parseLong(assignedToUserId.getValue()));
        return request;
    }

    private TaskRequest buildTaskRequest() {
        if (taskTitle.getValue() == null || taskTitle.getValue().isBlank()) {
            throw new IllegalArgumentException("Task title is required");
        }
        if (taskPriority.getValue() == null) {
            throw new IllegalArgumentException("Task priority is required");
        }
        TaskRequest request = new TaskRequest();
        request.setTitle(taskTitle.getValue());
        request.setDescription(taskDescription.getValue());
        request.setStatus(taskStatus.getValue());
        request.setPriority(taskPriority.getValue());
        request.setAssignedToUserId(parseLong(taskAssignedTo.getValue()));
        request.setDueDate(taskDueDate.getValue());
        return request;
    }

    private List<String> parseTags(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        String[] parts = raw.split(",");
        List<String> tags = new ArrayList<>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                tags.add(trimmed.toLowerCase(Locale.ROOT));
            }
        }
        return tags;
    }

    private Long parseLong(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String valueOrEmpty(Long value) {
        return value == null ? "" : value.toString();
    }

    private String safeValue(String value) {
        return value == null ? "" : value;
    }

    private void handleApiError(RestClientResponseException ex) {
        if (ex.getRawStatusCode() == 401) {
            SessionUtils.clear();
            UI.getCurrent().navigate(LoginView.class);
            return;
        }
        Notification.show("API error: " + ex.getRawStatusCode());
    }
}
