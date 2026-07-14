import java.io.File;
import java.util.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class LaunchOperationsTimeline {

    public List<LaunchPlan> readXML(String file) {
        List<LaunchPlan> list = new ArrayList<>();
        // TODO: Parse XML and populate launch plans
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new File(file));
            document.getDocumentElement().normalize();

            NodeList launchplan = document.getElementsByTagName("LaunchPlan");
            for (int i = 0; i < launchplan.getLength(); i++) {
                Element launchplanelement = (Element) launchplan.item(i);
                String planName = launchplanelement.getElementsByTagName("PlanName").item(0).getTextContent();

                List<Operation> operationsList = new ArrayList<>();
                NodeList operations = launchplanelement.getElementsByTagName("Operation");
                for (int j = 0; j < operations.getLength(); j++) {
                    Element operationsElement = (Element) operations.item(j);
                    int code = Integer
                            .parseInt(operationsElement.getElementsByTagName("Code").item(0).getTextContent());
                    String label = operationsElement.getElementsByTagName("Label").item(0).getTextContent();
                    int executionTime = Integer
                            .parseInt(operationsElement.getElementsByTagName("ExecutionTime").item(0).getTextContent());

                    List<Integer> requiresList = new ArrayList<>();
                    NodeList blockedByList = operationsElement.getElementsByTagName("BlockedBy");
                    if (blockedByList.getLength() > 0) {
                        Element blockedByElement = (Element) blockedByList.item(0);
                        NodeList requiresOperations = blockedByElement.getElementsByTagName("RequiresOperation");
                        for (int k = 0; k < requiresOperations.getLength(); k++) {
                            requiresList.add(Integer.parseInt(requiresOperations.item(k).getTextContent()));
                        }
                    }
                    operationsList.add(new Operation(code, label, executionTime, requiresList));
                }
                list.add(new LaunchPlan(planName, operationsList));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public void printTimeline(List<LaunchPlan> plans) {
        // TODO: Iterate and print each plan
        for (LaunchPlan plan : plans) {
            plan.print();
        }
    }
}
