package hu.blackbelt.judo.meta.ui.runtime;

import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.AddAction;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Axis;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Container;
import hu.blackbelt.judo.meta.ui.CreateAction;
import hu.blackbelt.judo.meta.ui.CrossAxisAlignment;
import hu.blackbelt.judo.meta.ui.DeleteAction;
import hu.blackbelt.judo.meta.ui.EditAction;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.LayoutType;
import hu.blackbelt.judo.meta.ui.MainAxisAlignment;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.PageType;
import hu.blackbelt.judo.meta.ui.RemoveAction;
import hu.blackbelt.judo.meta.ui.SetAction;
import hu.blackbelt.judo.meta.ui.TabController;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.Text;
import hu.blackbelt.judo.meta.ui.UnsetAction;
import hu.blackbelt.judo.meta.ui.ViewAction;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;

import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UiUtils {

	private static final Logger log = LoggerFactory.getLogger(UiUtils.class);
    /**
     * Check whether a visual element is a Flex object with vertical direction
     *
     * @param element visual element
     * @return true if the element is a Flex object with vertical direction, false otherwise
     */
    public static boolean isVerticalFlex(VisualElement element) {
    	return (element instanceof Flex) && ((Flex) element).getDirection().equals(Axis.VERTICAL);
    }
    
    /**
     * Check whether a visual element is a Flex object with horizontal direction
     *
     * @param element visual element
     * @return true if the element is a Flex object with horizontal direction, false otherwise
     */
    public static boolean isHorizontalFlex(VisualElement element) {
    	return (element instanceof Flex) && ((Flex) element).getDirection().equals(Axis.HORIZONTAL);
    }
    
    /**
     * Get the sum of the row values of a Container's children
     *
     * @param element a Container object
     * @return the sum of the row values of element's children
     */
    public static int getSumOfRows(Container element) {
    	int sum = element.getChildren().stream().map(c -> c.getRow()).mapToInt(Integer::valueOf).sum();
    	return sum > 0 ? sum : element.getRow();
    }
    
    /**
     * Get the maximum of the row values of a Container's children
     *
     * @param element a Container object
     * @return the maximum of the row values of element's children
     */
    public static int getMaxOfRows(Container element) {
    	return element.getChildren().stream().map(c -> c.getRow()).mapToInt(Integer::valueOf).max().orElse(element.getRow());
    }

    /**
     * Get the sum of the col values of a Container's children
     *
     * @param element a Container object
     * @return the sum of the col values of element's children
     */
    public static int getSumOfCols(Container element) {
    	int sum = element.getChildren().stream().map(c -> c.getCol()).mapToInt(Integer::valueOf).sum();
    	return sum > 0 ? sum : element.getCol();
    }
    
    /**
     * Get the maximum of the col values of a Container's children
     *
     * @param element a Container object
     * @return the maximum of the col values of element's children
     */
    public static int getMaxOfCols(Container element) {
    	return element.getChildren().stream().map(c -> c.getCol()).mapToInt(Integer::valueOf).max().orElse(element.getCol());
    }
    
    /**
     * Resets the col value of an element if the given value is less than the current col value.
     *
     * @param element a VisualElement object
     * @param width the desired col value of the element (if the actual col value is greater, the desired value will be set)
     */
    private static void shrinkColSize(VisualElement element, int width) {
    	if (element.getCol() > width) {
    		element.setCol(width);
    	}
    }
    
    /**
     * Resets the row value of an element if the current row value is less than the given value.
     *
     * @param element a VisualElement object
     * @param height the desired row value of the element (if the actual row value is less, the desired value will be set)
     */
    private static void extendRowSize(VisualElement element, int height) {
    	if (element.getRow() < height) {
    		element.setRow(height);
    	}
    }

    /**
     * Decides whether the given visual element should be reorganized horizontally, meaning that its contained elements do not fit inside the element.
     *
     * @param element a VisualElement object
     * @return true if the element is a Flex object with horizontal direction and the sum of the col values of its children is greater than its own col value, false otherwise
     */
    private static boolean mustOrganizeHorizontally(VisualElement element) {
    	if (isHorizontalFlex(element)) {
    		int sum = getSumOfCols((Container) element);
    		int width = element.getCol();
    		return sum > width;
    	} else {
    		return false;
    	}
    }
    
    /**
     * Recursively regroups child elements of a container Visual Element, if they don't fit horizontally within the container element,
     * at the same time recalculates row value of the containers, if the children don't fit vertically.
     * Tab Elements of a TabController are first resized horizontally to match the TabController size. Tab elements are than reorganized recursively, then the row values are set to the biggest row value of all elements.
     *
     * @param element a VisualElement object
     * @param width the requested column
     */
    public static void organizeElements(VisualElement element, int width) {
    	if ((element instanceof Container)) {
    		
    		element.setCol(width);
    		ListIterator<VisualElement> childIterator = ((Container) element).getChildren().listIterator();
    		
    		if (mustOrganizeHorizontally(element)) {
    			Flex inner = newFlexBuilder()
    					.withName(element.getName() + "Inner")
    					.withDirection(Axis.VERTICAL)
    					.withMainAxisAlignment(MainAxisAlignment.START)
    					.withCrossAxisAlignment(CrossAxisAlignment.CENTER)
    					.withCol(element.getCol())
    					.withRow(1)
    					.build();
    			int groupCounter = 1;
    			Flex group = newFlexBuilder()
    					.withName(inner.getName() + "Group" + (groupCounter++))
    					.withDirection(Axis.HORIZONTAL)
    					.withCol(element.getCol())
    					.withRow(1)
    					.build();
    			inner.getChildren().add(group);
    			int columnCounter = 0;
        		
        		while (childIterator.hasNext()) {
        	    	VisualElement child = childIterator.next();
        	    	shrinkColSize(child, width);
        	       	
        	   		if (width < columnCounter + child.getCol()) {
        	   			group = newFlexBuilder().withName(inner.getName() + "Group" + (groupCounter++)).withDirection(Axis.HORIZONTAL).withCol(width).withRow(1).build();
        	   			inner.getChildren().add(group);
        	   			inner.setRow(inner.getRow() + group.getRow());
        	   			columnCounter = 0;
        	   		}
        	    		
        	   		childIterator.remove();
        	   		group.getChildren().add(child);
        	   		columnCounter += child.getCol();
        	   		
        	   		organizeElements(child, child.getCol());
        	   		
        	   		if (group.getRow() < child.getRow()) {
        	   			inner.setRow(inner.getRow() - group.getRow());
        	   			group.setRow(child.getRow());
        	   			inner.setRow(inner.getRow() + group.getRow());
        	   		}
        		}
        	    ((Container) element).getChildren().add(inner);
        	    extendRowSize(element, inner.getRow());
        	    
    		} else {
    			
    			boolean horizontal = isHorizontalFlex(element);
    			int height = 0;
    			
    			while(childIterator.hasNext()) {
    				
    				VisualElement child = childIterator.next();
    		    	shrinkColSize(child, width);
    		    	
    		    	organizeElements(child, child.getCol());
    		    	
    		    	if (horizontal) {
    		    		if (height < child.getRow()) {
    		    			height = child.getRow();
    		    		}
    		    	} else {
    		    		height += child.getRow();
    		    	}
    			}
    			extendRowSize(element, height);
    		}
        } else if (element instanceof TabController) {
        	((TabController) element).getTabs().stream().forEach(t -> {
        		t.getElement().setCol(element.getCol());
        		
        		organizeElements(t.getElement(), t.getElement().getCol());
        		
        		if (element.getRow() < t.getElement().getRow()) {
        			element.setRow(t.getElement().getRow());
        		}
        	});

        	int rowSize = element.getRow();
        	
        	((TabController) element).getTabs().stream().forEach(t -> {
        		t.getElement().setRow(rowSize);
        	});

        	element.setRow(rowSize + ((TabController) element).getControllerRow());
        	
        } else if (element instanceof Table) {
        	
        	int maxVisibleElements = ((Table)element).getRow();
        	int maxColRow = ((Table)element).getColumns().stream().map(c -> c.getRow()).mapToInt(Integer::valueOf).max().orElse(element.getRow());
        	int newRow = maxColRow * (maxVisibleElements + 1);
        	((Table)element).setRow(newRow);
        	
        }
    }

    /**
     * Organizes the elements of the given application according to the given col value.
     * Iterates through the page definitions of the application, and organizes its page containers, if they have the given layout type.
     *
     * @param application	the application to be organized
     * @param layoutName	name of the layout type
     * @param layoutCol		col of the layout type
     */
	public static void organizeApplication(Application application, String layoutName, int layoutCol) {
		
		LayoutType layout = application.getLayoutTypes().stream().filter(l -> l.getName().equals(layoutName)).findFirst()
				.orElse(newLayoutTypeBuilder().withName(layoutName).withCols(layoutCol).withOriginal(false).build());
    	
    	if (!application.getLayoutTypes().contains(layout)) {
    		application.getLayoutTypes().add(layout);
    	}
    	
    	application.getPages().stream().forEach(p -> {
    		
    		Optional<PageContainer> existingByName = p.getContainers().stream().filter(c -> c.getLayoutType().equals(layout)).findAny();
    		Optional<PageContainer> cloneable = p.getContainers().stream().filter(c -> c.getLayoutType().isOriginal()).findAny();

    		if (!existingByName.isPresent()) {
				if (cloneable.isPresent()) {
					PageContainer newContainer =  clonePageContainerWithLayoutType(cloneable.get(), layout);
					organizeElements(newContainer, layoutCol);
				} else {
					throw new IllegalStateException("PageDefinition " + p.getFQName() + " must have at least one original page container") ;
				}
			}
    	});
	}

    /**
     * Clones the given PageContainer with the requested LayoutType.
     * The cloned PageContainer is then added to the containers of the PageDefinition.
     *
     * @param containerToClone	the page container that needs to be cloned
     * @param layoutType		the layout type of the copy of the container
     * @return the cloned PageContainer
     */
	public static PageContainer clonePageContainerWithLayoutType(PageContainer containerToClone, LayoutType layoutType) {
		PageDefinition pageDefinition = (PageDefinition) containerToClone.eContainer();
		String name = layoutType.getName();
		
		PageContainer newPageContainer = EcoreUtil.copy(containerToClone);
		usePageContainer(newPageContainer)
			.withName(name)
			.withLayoutType(layoutType)
			.build();
		
		usePageDefinition(pageDefinition)
			.withContainers(newPageContainer)
			.build();

		return newPageContainer;
	}
	
    /**
    * Adds new group of instance action buttons for each page container of the given page definition. For create and edit actions target is also calculated.
    *
    * @param pageDefinition	the page definition for which instance actions are to be generated
    * @param application 
    */
	public static void addInstanceActionsToPage(PageDefinition pageDefinition, Application application, boolean preview) {
		RelationType relationType = pageDefinition.getRelationType();
		ClassType classType = pageDefinition.getTargetClassType();
		
		if (pageDefinition.getPageType().equals(PageType.CREATE) || pageDefinition.getPageType().equals(PageType.UPDATE)) {
			
			pageDefinition.getContainers().stream().forEach(p -> {
				Flex buttonGroup = createGroupForInstanceActionButtons(p);
				if (!preview) {
					useFlex(buttonGroup).withChildren(createButton("back", "BACK", 2, newBackActionBuilder().build())).build();
					useFlex(buttonGroup).withChildren(createButton("save", "SAVE", 2, newSaveActionBuilder().build())).build();
				} else {
					useFlex(buttonGroup).withChildren(createPreviewButton("back", "BACK", 2)).build();
					useFlex(buttonGroup).withChildren(createPreviewButton("save", "SAVE", 2)).build();
				}
			});

		} else if (pageDefinition.getPageType().equals(PageType.VIEW)) {
			
			if (classType == null) {
				throw new IllegalStateException("View type page: " + pageDefinition.getName() + " have to be mapped to a class tpye or a relation type or an operation parameter type.");
			}
			
			pageDefinition.getContainers().stream().forEach(p -> {
				Flex buttonGroup = createGroupForInstanceActionButtons(p);
				useFlex(buttonGroup).withChildren(createButton("back", "BACK", 2, newBackActionBuilder().build())).build();

				if (classType.getIsClassBehaviourTypeDeletable()) {
					if (!preview) {
						useFlex(buttonGroup).withChildren(createButton("delete", "DELETE", 2, newDeleteActionBuilder().build())).build();
					} else {
						useFlex(buttonGroup).withChildren(createPreviewButton("delete", "DELETE", 2)).build();
					}
				}
				
				if (classType.getIsClassBehaviourTypeUpdatable()) {
					if (!preview) {
						Optional<PageDefinition> target = getTargetPage(application, relationType, PageType.UPDATE);
						if (target.isPresent()) {
							Button editButton = createButton("edit", "EDIT", 2, newEditActionBuilder().build());
							((EditAction)editButton.getAction()).setTarget(target.get());
							useFlex(buttonGroup).withChildren(editButton).build();
						} else {
							log.warn("No update page defined for: " + pageDefinition.getName() + " - " + ((ClassType)relationType.eContainer()).getName() + "." + relationType.getName());
						}
					} else {
						useFlex(buttonGroup).withChildren(createPreviewButton("edit", "EDIT", 2)).build();
					}

				}
			});

		} else if (pageDefinition.getPageType().equals(PageType.TABLE)) {
			
			if (relationType == null) {
				throw new IllegalStateException("Table type page: " + pageDefinition.getName() + " have to be mapped to a relation type.");
			}
			
			pageDefinition.getContainers().stream().forEach(p -> {
				Flex buttonGroup = createGroupForInstanceActionButtons(p);

				if (!relationType.isIsAccess()) {
					if (!preview) {
						useFlex(buttonGroup).withChildren(createButton("back", "BACK", 2, newBackActionBuilder().build())).build();
					} else {
						useFlex(buttonGroup).withChildren(createPreviewButton("back", "BACK", 2)).build();
					}
				}
				
				if (relationType.getIsRelationBehaviourTypeCreatable()) {
					if (!preview) {
						Optional<PageDefinition> target = getTargetPage(application, relationType, PageType.CREATE);
						if (target.isPresent()) {
							Button createButton = createButton("create", "CREATE", 2, newCreateActionBuilder().build());
							((CreateAction)createButton.getAction()).setTarget(target.get());
							useFlex(buttonGroup).withChildren(createButton).build();
						} else {
							log.warn("No create page defined for: " + pageDefinition.getName() + " - " + ((ClassType)relationType.eContainer()).getName() + "." + relationType.getName());
						}
					} else {
						useFlex(buttonGroup).withChildren(createPreviewButton("create", "CREATE", 2)).build();
					}
				}
				
				if (relationType.getIsRelationBehaviourTypeSetable()) {
					if (!preview) {
						useFlex(buttonGroup).withChildren(createButton("set", "SET", 2, newSetActionBuilder().build())).build();
					} else {
						useFlex(buttonGroup).withChildren(createPreviewButton("set", "SET", 2)).build();
					}
				}
				
				if (relationType.getIsRelationBehaviourTypeUnsetable()) {
					if (!preview) {
						useFlex(buttonGroup).withChildren(createButton("unset", "UNSET", 2, newUnsetActionBuilder().build())).build();
					} else {
						useFlex(buttonGroup).withChildren(createPreviewButton("unset", "UNSET", 2)).build();
					}
				}
				
				if (relationType.getIsRelationBehaviourTypeAddable()) {
					if (!preview) {
						useFlex(buttonGroup).withChildren(createButton("add", "ADD", 2, newAddActionBuilder().build())).build();
					} else {
						useFlex(buttonGroup).withChildren(createPreviewButton("add", "ADD", 2)).build();
					}
				}
			});
		}
	}
	
    /**
    * Creates a new vertical flex within the given page container and adds a new horizontal group for instance action buttons and another flex to group the original elements of the page container.
    * The new vertical flex will be the only child of the page container after.
    * 
    * @param pageContainer	the page container that is reorganized in order to fit action buttons within
    * @return the flex that will contain the instance buttons
    */
	private static Flex createGroupForInstanceActionButtons(PageContainer pageContainer) {

		Flex newGroup = createFlex(pageContainer.getName(), pageContainer.getCol(), Axis.VERTICAL);
		Flex newGroupForButtons = createFlex("instanceActions", pageContainer.getCol(), Axis.HORIZONTAL);
		Flex newGroupForChildren = createFlex(pageContainer.getName(), pageContainer.getCol(),
				pageContainer.getDirection().equals(Axis.HORIZONTAL) ? Axis.HORIZONTAL : Axis.VERTICAL);

		useFlex(newGroup).withChildren(newGroupForButtons).build();
		useFlex(newGroup).withChildren(newGroupForChildren).build();
		
		ListIterator<VisualElement> childIterator = pageContainer.getChildren().listIterator();
		while(childIterator.hasNext()) {
			VisualElement child = childIterator.next();
			childIterator.remove();
			useFlex(newGroupForChildren).withChildren(child).build();
		}
		pageContainer.getChildren().add(newGroup);
		
		return newGroupForButtons;
	}
	
    /**
    * Adds new group of instance action buttons for the given table. For create and edit actions target is also calculated.
    *
    * @param table	the page definition for which instance actions are to be generated
    * @param application 
    */
	public static void addActionsToTable(Table table, Application application, boolean preview) {
		RelationType relationType = table.getRelationType();
		ClassType classType = table.getTargetClassType();
		
		if (relationType != null) {

			Optional<PageDefinition> viewTarget = getTargetPage(application, relationType, PageType.VIEW);
			
			if (viewTarget.isPresent()) {
				if (!preview) {
					ViewAction viewAction = newViewActionBuilder().withTarget(viewTarget.get()).build();
					useTable(table).withRowActions(viewAction).build();
				}
			} else {
				log.warn("No view page defined for: " + table.getName() + " - " + ((ClassType)relationType.eContainer()).getName() + "." + relationType.getName());
			}
			
			if (classType.getIsClassBehaviourTypeDeletable()) {
				if (!preview) {
					DeleteAction deleteAction = newDeleteActionBuilder().build();
					useTable(table).withRowActions(deleteAction).build();
				}
			}
			
			if (classType.getIsClassBehaviourTypeUpdatable()) {
				if (!preview) {
					Optional<PageDefinition> updateTarget = getTargetPage(application, relationType, PageType.UPDATE);
					if (updateTarget.isPresent()) {
						EditAction editAction = newEditActionBuilder().withTarget(updateTarget.get()).build();
						useTable(table).withRowActions(editAction).build();
					} else {
						log.warn("No update page defined for: " + table.getName() + " - " + ((ClassType)relationType.eContainer()).getName() + "." + relationType.getName());
					}
				}
			}
			
			if (relationType.getIsRelationBehaviourTypeRemovable()) {
				if (!preview) {
					RemoveAction removeAction = newRemoveActionBuilder().build();
					useTable(table).withRowActions(removeAction).build();
				}
			}			
			if (relationType.getIsRelationBehaviourTypeUnsetable()) {
				if (!preview) {
					UnsetAction unsetAction = newUnsetActionBuilder().build();
					useTable(table).withRowActions(unsetAction).build();
				}
			}
			
			if (relationType.getIsRelationBehaviourTypeCreatable() || relationType.getIsRelationBehaviourTypeAddable() || relationType.getIsRelationBehaviourTypeSetable()) {
				
				createRelationActionButtonsForTable(table, application, preview);
			}
		}
	}
	
	private static void createRelationActionButtonsForTable(Table table, Application application, boolean preview) {
		
		RelationType relationType = table.getRelationType();
		
		Flex tableContainer = (Flex)table.eContainer();
		int tableIndex = tableContainer.getChildren().indexOf(table);
		Flex buttonGroup = createFlex("tableActions", table.getCol(), Axis.HORIZONTAL);
		if (tableContainer.getChildren().size() == 2 && tableContainer.getChildren().get(0) instanceof Text) {
			tableContainer.getChildren().add(1, buttonGroup);
		} else if (tableContainer.getChildren().size() == 1 && tableContainer.getChildren().get(0) instanceof Table) {
			tableContainer.getChildren().add(0, buttonGroup);
		} else {
			tableContainer.getChildren().add(tableIndex, buttonGroup);
		}
		
		
		if (relationType.getIsRelationBehaviourTypeCreatable()) {
			if (!preview) {
				Optional<PageDefinition> target = getTargetPage(application, relationType, PageType.CREATE);
				if (target.isPresent()) {
					Button createButton = createButton("create", "CREATE", 2, newCreateActionBuilder().build());
					CreateAction action = ((CreateAction)createButton.getAction());
					useCreateAction(action).withTarget(target.get()).build();
					useCreateAction(action).withDataElement(relationType).build();
					useFlex(buttonGroup).withChildren(createButton).build();
				} else {
					log.warn("No update page defined for: " + table.getName() + " - " + ((ClassType)relationType.eContainer()).getName() + "." + relationType.getName());
				}
			} else {
				useFlex(buttonGroup).withChildren(createPreviewButton("create", "CREATE", 2)).build();
			}
		}
		
		if (relationType.getIsRelationBehaviourTypeSetable()) {
			if (!preview) {
				Button setButton = createButton("set", "SET", 2, newSetActionBuilder().build());
				SetAction action = ((SetAction)setButton.getAction());
				useSetAction(action).withDataElement(relationType).build();
				useFlex(buttonGroup).withChildren(setButton).build();
			} else {
				useFlex(buttonGroup).withChildren(createPreviewButton("set", "SET", 2)).build();
			}
		}
		
		if (relationType.getIsRelationBehaviourTypeAddable()) {
			if (!preview) {
				Button addButton = createButton("add", "ADD", 2, newAddActionBuilder().build());
				AddAction action = ((AddAction)addButton.getAction());
				useAddAction(action).withDataElement(relationType).build();
				useFlex(buttonGroup).withChildren(addButton).build();
			} else {
				useFlex(buttonGroup).withChildren(createPreviewButton("add", "ADD", 2)).build();
			}
		}
	}
    
    /**
    * Creates a button with the given parameters
    * 
    * @param name the name value of the button
    * @param label the label value of the button
    * @param col the col value of the button
    * @param action the action to be added to the button
    * @return the newly created Button
    */
	private static Button createButton(String name, String label, int col, Action action) {
		return newButtonBuilder()
				.withName(name)
				.withLabel(label)
				.withCol(col)
				.withAction(action)
				.build();
	}
	
	private static Button createPreviewButton(String name, String label, int col) {
		return newButtonBuilder()
				.withName(name)
				.withLabel(label)
				.withCol(col)
				.withAction(newBackActionBuilder().build())
				.build();
	}
	
    /**
    * Creates a flex with the given parameters
    * 
    * @param name the name value of the flex
    * @param col the col value of the flex
    * @param axis the direction of the flex
    * @return the newly created Flex
    */
	private static Flex createFlex(String name, int col, Axis axis) {
		return newFlexBuilder()
				.withName(name)
				.withCol(col)
				.withDirection(axis)
				.build();
	}
	
    /**
    * In the given application finds the page definition that is mapped to the given relation type and has the given page type.
    * 
    * @param application 
    * @param relationType 
    * @param pageType 
    * @return the optional page defintion found
    */
	private static Optional<PageDefinition> getTargetPage(Application application, RelationType relationType, PageType pageType) {
		return application.getPages().stream()
				.filter(page -> page.getPageType().equals(pageType) && page.getRelationType().equals(relationType)).findFirst();
	}
	
	public static boolean isTablePage(Table table) {
		PageDefinition pageDefinition = table.getPageDefinition();
		return pageDefinition != null ? pageDefinition.getPageType().equals(PageType.TABLE) : false;
	}
	
	private static Flex wrapTable(Table table) {
		Container tableContainer = (Container)table.eContainer();
		int tableIndex = tableContainer.getChildren().indexOf(table);
		Flex wrapper = createFlex(table.getName(), table.getCol(), Axis.VERTICAL);
		useFlex(wrapper).withChildren(table).build();
		tableContainer.getChildren().add(tableIndex, wrapper);
		return wrapper;
	}
	
	public static void wrapAndLabelTable(Table table) {
		
		Flex wrapper = wrapTable(table);
		
		if (!isTablePage(table) && (table.getLabel() != null || table.getIcon() != null)) {
			int tableIndex = wrapper.getChildren().indexOf(table);
			Text label = newTextBuilder()
					.withCol(table.getCol())
					.withName(table.getName() + "Label")
					.build();
			
			if (table.getLabel() != null) {
				useText(label).withLabel(table.getLabel()).build();
			}
			
			if (table.getIcon() != null) {
				useText(label).withLeadingIcon(newIconBuilder().withName(table.getIcon()).build()).build();
			}
			
			wrapper.getChildren().add(tableIndex, label);
		}
	}
	
    /**
     * Get all contents with a type from resource set of a given EObject.
     *
     * @param eObject EObject in the resource set
     * @param clazz   type class for filtering
     * @param <T>     type for filtering
     * @return stream of contents
     */
    public static <T> Stream<T> getAllContents(final EObject eObject, final Class<T> clazz) {
        if (eObject.eResource() == null) {
            throw new IllegalStateException("No object added to resource - " + eObject.eClass().toString());
        }
        final ResourceSet resourceSet = eObject.eResource().getResourceSet();
        if (resourceSet == null) {
            throw new IllegalStateException("No resource in resourceset");
        }
        final Iterable<Notifier> uiContents = resourceSet::getAllContents;
        return StreamSupport.stream(uiContents.spliterator(), true).filter(e -> clazz.isAssignableFrom(e.getClass()))
                .map(e -> (T) e);
    }
}
