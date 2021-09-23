package hu.blackbelt.judo.meta.ui.runtime;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.MemberType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.meta.ui.data.StringType;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;

import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import static hu.blackbelt.judo.meta.ui.data.util.builder.DataBuilders.*;
import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.uiModelResourceSupportBuilder;
import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;
import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.newApplicationBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class UiValidationTest {

    UiModelResourceSupport uiModelSupport;
    
    private static final Logger logger = LoggerFactory.getLogger(UiValidationTest.class);
    private final String createdSourceModelName = "urn:Ui.model";

    private Log log = new Slf4jLog();
    private UiModel uiModel;
    @BeforeEach
    void setUp() {

        uiModelSupport = uiModelResourceSupportBuilder()
                .uri(URI.createFileURI(createdSourceModelName))
                .build();
        
        uiModel = UiModel.buildUiModel()
        		.uiModelResourceSupport(uiModelSupport)
                .name("test")
                .build();
    }

    private void runEpsilon (Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        try {
            UiEpsilonValidator.validateUi(log,
            		uiModel,
                    UiEpsilonValidator.calculateUiValidationScriptURI(),
                    expectedErrors,
                    expectedWarnings);
        } catch (EvlScriptExecutionException ex) {
            logger.error("EVL failed", ex);
            logger.error("\u001B[31m - expected errors: {}\u001B[0m", expectedErrors);
            logger.error("\u001B[31m - unexpected errors: {}\u001B[0m", ex.getUnexpectedErrors());
            logger.error("\u001B[31m - errors not found: {}\u001B[0m", ex.getErrorsNotFound());
            logger.error("\u001B[33m - expected warnings: {}\u001B[0m", expectedWarnings);
            logger.error("\u001B[33m - unexpected warnings: {}\u001B[0m", ex.getUnexpectedWarnings());
            logger.error("\u001B[33m - warnings not found: {}\u001B[0m", ex.getWarningsNotFound());
            throw ex;
        }
    }

    @Test
    void testPopupActions() throws Exception {

        LayoutType layoutType = newLayoutTypeBuilder().withName("test").withCols(8).build();
        PageDefinition page = newPageDefinitionBuilder().withName("page").withPageType(PageType.VIEW).build();
        PageContainer pageContainer = newPageContainerBuilder().withLayoutType(layoutType).withName("pageFlex").withCol(12).withRow(2).withDirection(Axis.HORIZONTAL).build();
        usePageDefinition(page).withContainers(pageContainer).build();

        Flex pageFlexCh1 = newFlexBuilder().withName("pageFlexCh1").withCol(6).withRow(3).withDirection(Axis.HORIZONTAL).build();
        Button button1 = newButtonBuilder().withName("button1").withAction(newPopupActionBuilder().withName("popup0").build()).build();
        PopupAction popupAction = newPopupActionBuilder().withName("popup1").build();
        Button button2 = newButtonBuilder().withName("button2")
                    .withAction(newPopupActionBuilder().withName("popup2")
                        .withItems(popupAction).build()).build();

        Button button3 = newButtonBuilder().withName("button3")
                .withAction(newPopupActionBuilder().withName("popup3")
                        .withItems(newCallOperationActionBuilder().withName("callop1").build(),
                                newCallOperationActionBuilder().withName("callop2").build()).build()).build();
        usePageDefinition(page).withActions(button1.getAction(), button2.getAction(), button3.getAction(), popupAction).build();

        useFlex(pageContainer).withChildren(pageFlexCh1).build();
        useFlex(pageFlexCh1).withChildren(button1, button2, button3).build();

        ClassType actor = newClassTypeBuilder().withName("Actor").withIsActor(true).build();
        ClassType type = newClassTypeBuilder().withName("Type").withIsActor(true).build();

        RelationType access = newRelationTypeBuilder().withName("access").withTarget(type).withIsAccess(true).withIsCollection(true).build();
        useClassType(actor).withRelations(access).build();

        OperationType op1 = newOperationTypeBuilder().withName("op1").build();
        OperationType op2 = newOperationTypeBuilder().withName("op2").build();

        useClassType(type).withOperations(op1, op2).build();

        useCallOperationAction((CallOperationAction)((PopupAction)button3.getAction()).getItems().get(0))
                .withOperation(op1).build();
        useCallOperationAction((CallOperationAction)((PopupAction)button3.getAction()).getItems().get(1))
                .withOperation(op2).build();

        Application app = newApplicationBuilder().
                withName("APP")
                .withLayoutTypes(layoutType)
                .withDataElements(actor)
                .withActor(actor)
                .withPages(page)
                .withDashboard(page)
                .build();

        uiModel.addContent(app);

        runEpsilon(ImmutableList.of(
        		"PopupActionItemsAreValid|Actions of popup action button APP::page::pageFlex::pageFlexCh1::button3 must belong to APP::page",
        		"PopupActionItemsAreValidKind|Actions of popup action button APP::page::pageFlex::pageFlexCh1::button2 cannot have popup actions as items."),
                ImmutableList.of("PopupActionItemsAreDefined|Popup action of button APP::page::pageFlex::pageFlexCh1::button1 should have at least one item"));

    }
    
    @Test
    void testMasks() throws Exception {
    	StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
    	AttributeType atr1 = newAttributeTypeBuilder().withName("atr1")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
    	AttributeType atr2 = newAttributeTypeBuilder().withName("atr2")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
    	AttributeType atr3 = newAttributeTypeBuilder().withName("atr3")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
    	AttributeType atr4 = newAttributeTypeBuilder().withName("atr4")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
    	
        PageDefinition viewPage1 = newPageDefinitionBuilder().withName("page1").withPageType(PageType.VIEW).build();
        PageDefinition viewPage2 = newPageDefinitionBuilder().withName("page2").withPageType(PageType.VIEW).build();
        PageDefinition tablePage = newPageDefinitionBuilder().withName("table page").withPageType(PageType.TABLE).build();
        
        ClassType actor = newClassTypeBuilder().withName("Actor").withIsActor(true).build();
        ClassType class1 = newClassTypeBuilder().withName("class1").withAttributes(atr1).build();
        ClassType class2 = newClassTypeBuilder().withName("class2").withAttributes(atr2).build();

        RelationType access = newRelationTypeBuilder().withName("access").withTarget(class1).withIsAccess(true).withIsCollection(true).build();
        RelationType relation = newRelationTypeBuilder().withName("relation").withTarget(class2).withIsCollection(true).build();
        
        useClassType(actor).withRelations(access).build();
        useClassType(class1).withRelations(relation).build();
        
        MaskRelation maskRelation1 = newMaskRelationBuilder().withRelationType(access).withAttributeTypes(atr3).build();
        Mask mask1 = newMaskBuilder().withAttributeTypes(atr4).withMaskRelations(maskRelation1).build();
        MaskRelation maskRelation2 = newMaskRelationBuilder().withRelationType(relation).withAttributeTypes(atr3).build();
        Mask mask2 = newMaskBuilder().withAttributeTypes(atr4).withMaskRelations(maskRelation2).build();
        MaskRelation maskRelation3 = newMaskRelationBuilder().withRelationType(relation).withAttributeTypes(atr3).build();
        Mask mask3 = newMaskBuilder().withAttributeTypes(atr1).withMaskRelations(maskRelation3).build();
        
        usePageDefinition(viewPage1).withMask(mask1).withDataElement(access).build();
        usePageDefinition(tablePage).withMask(mask2).withDataElement(access).build();
        usePageDefinition(viewPage2).withMask(mask3).withDataElement(access).build();
    	
    	Application app = newApplicationBuilder().
                withName("APP")
                .withDataElements(actor)
                .withActor(actor)
                .withPages(viewPage1, tablePage, viewPage2)
                .build();
    	
    	uiModel.addContent(app);
    	
    	runEpsilon(ImmutableList.of(
        		"MaskAttributesAreValid|Mask of page1 contains invalid attributes: atr4.",
        		"MaskAttributesAreValid|Mask of table page contains invalid attributes: atr4.",
        		"MaskRelationIsValid|Mask relation of page1 contains invalid relation: access.",
    			"TablePageMaskRelationIsValid|Table mask relation of table page contains invalid relation: relation.",
    			"MaskRelationAttributeTypesAreValid|Mask relation of page2 contains invalid attributes: atr3."),
                ImmutableList.of());
    }
}
