package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ValidationException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.opencsv.CSVReader;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class SchemaParserService {

    private final ObjectMapper jsonMapper = new ObjectMapper();
    private final XmlMapper xmlMapper= new XmlMapper();

    public String parseFile(MultipartFile file)
    {
        if(file==null||file.isEmpty())
        {
            throw new ValidationException("File is Empty");
        }

        String fileName = file.getOriginalFilename();
        if(fileName==null)
        {
            throw new ValidationException("File name is missing");
        }

        String content ;

        try {
            content = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch(Exception e)
        {
            throw new RuntimeException("Failed to read file : "+e.getMessage());
        }

        String extension = fileName.substring(fileName.lastIndexOf(".")+1).toLowerCase();

        List<Map<String,String>> fields ;

        switch (extension)
        {
            case "json" :
                fields = parseJson(content);
                break;
            case "csv" :
                fields = parseCsv(content);
                break;
            case "xml" :
                fields = parseXml(content);
                break;
            default:
                throw new InvalidOperationException("Unsupported File Type");
        }

        if(fields.isEmpty())
        {
            throw new ValidationException("No fields discovered from file");
        }

        try {
            return jsonMapper.writeValueAsString(fields);
        }
        catch (Exception e)
        {
            throw new RuntimeException("Failed to serialize parsed fields "+e.getMessage());
        }
    }

    private List<Map<String,String>> parseJson(String content)
    {
        List<Map<String,String>> fields = new ArrayList<>();

        try {
            JsonNode root = jsonMapper.readTree(content);

            if(root.isArray()&&!root.isEmpty())
            {
                flattenJsonNode(root.get(0),"",fields);
            }
            else if(root.isObject())
            {
                flattenJsonNode(root,"",fields);
            }
            else {
                throw new InvalidOperationException("JSON must be an Object or array of Object");
            }
        } catch(RuntimeException e)
        {
            throw e;
        }
        catch(Exception e)
        {
            throw new InvalidOperationException("Invalid JSON : "+e.getMessage());
        }
        return fields ;
    }

    private void flattenJsonNode(JsonNode node, String prefix, List<Map<String, String>> fields) {

        Iterator<String> fieldNames = node.fieldNames();

        while(fieldNames.hasNext())
        {
            String fieldName = fieldNames.next();
            JsonNode value = node.get(fieldName);

            String fullPath = prefix.isEmpty()?fieldName:prefix+"."+fieldName;

            if(value.isObject())
            {
                if(isDynamicObject(value)) {
                    JsonNode firstChild = value.elements().next();
                    flattenJsonNode(firstChild, fullPath+"[*]", fields);
                }
                else {
                    flattenJsonNode(value, fullPath, fields);
                }
            }
            else if(value.isArray()){
                if(value.isEmpty())
                {
                    Map<String,String> field = new HashMap<>();
                    field.put("fieldName",fullPath+"[]");
                    field.put("dataType","ARRAY");
                    field.put("Sample Value","[]");
                    fields.add(field);
                }
                else if(value.get(0).isObject()){

                    flattenJsonNode(value.get(0),fullPath+"[]",fields);
                }
                else {
                    JsonNode firstElement = value.get(0);
                    Map<String,String> field = new HashMap<>();
                    field.put("fieldPath",fullPath+"[]");
                    field.put("dataType",detectPrimitiveType(firstElement));
                    field.put("Sample Value",truncate(value.toString(),100));
                    fields.add(field);
                }
            }
            else {
                Map<String,String> field = new HashMap<>();
                field.put("fieldPath",fullPath);

               if((value.isLong()||value.isInt())&&value.asLong()>1000000000000L)
               {
                   field.put("dataType","TIMESTAMP");
               }
               else {
                   field.put("dataType",detectPrimitiveType(value));
               }
               field.put("Sample Value",truncate(value.asText(),100));

                fields.add(field);
                
            }
        }

    }

    private List<Map<String,String>> parseCsv(String content)
    {
        List<Map<String,String>> fields = new ArrayList<>();

        try(CSVReader reader = new CSVReader(new StringReader(content)))
        {
            String[] headers = reader.readNext();

            if(headers==null||headers.length==0)
            {
                throw new InvalidOperationException("CSV File without headers is not accepted");
            }

            String[] firstDataRow = reader.readNext();

            for(int i = 0 ; i< headers.length ; i++)
            {
                String header = headers[i].trim();

                if(header.isEmpty())
                {
                    continue;
                }

                Map<String,String> field = new HashMap<>();
                field.put("fieldPath",header);
                field.put("dataType","STRING");

                if(firstDataRow!=null&&i<firstDataRow.length)
                {
                    String sampleValue = firstDataRow[i].trim();
                    field.put("Sample Value",truncate(sampleValue,100));

                }
                fields.add(field);
            }

        }
        catch(RuntimeException e)
        {
            throw e;
        }
        catch(Exception e)
        {
            throw new InvalidOperationException("Invalid CSV : "+e.getMessage());
        }
        return fields;
    }

    private List<Map<String,String>> parseXml(String content)
    {
        List<Map<String,String>> fields = new ArrayList<>();

        try {
            JsonNode root = xmlMapper.readTree(content.getBytes(StandardCharsets.UTF_8));

            flattenXmlNode(root,"",fields);

        } catch(RuntimeException e)
        {
            throw e;
        }
        catch(Exception e)
        {
            throw new InvalidOperationException("Invalid XML : "+e.getMessage());
        }
        return fields ;
    }

    private void flattenXmlNode(JsonNode node, String prefix, List<Map<String, String>> fields) {

        Iterator<String> fieldNames = node.fieldNames();

        while(fieldNames.hasNext())
        {
            String fieldName = fieldNames.next();
            JsonNode value = node.get(fieldName);

            String fullPath = prefix.isEmpty()?fieldName:prefix+"."+fieldName;

            if(value.isNull())
            {
                Map<String,String> field = new HashMap<>();
                field.put("fieldName",fullPath+"[]");
                field.put("dataType","STRING");
                field.put("Sample Value","NULL");
                field.put("nullable","TRUE");
                fields.add(field);
            }
            else if(value.isObject())
            {
                flattenXmlNode(value, fullPath, fields);
            }
            else if(value.isArray()){
                if(value.isEmpty())
                {
                    Map<String,String> field = new HashMap<>();
                    field.put("fieldName",fullPath+"[]");
                    field.put("dataType","ARRAY");
                    field.put("Sample Value","[]");
                    fields.add(field);
                }
                else if(value.get(0).isObject()){

                    flattenXmlNode(value.get(0),fullPath+"[]",fields);
                }
                else {
                    JsonNode firstElement = value.get(0);
                    Map<String,String> field = new HashMap<>();
                    field.put("fieldPath",fullPath+"[]");
                    field.put("dataType",detectPrimitiveType(firstElement));
                    field.put("Sample Value",truncate(value.toString(),100));
                    fields.add(field);
                }
            }
            else {
                Map<String,String> field = new HashMap<>();
                field.put("fieldPath",fullPath);

                if((value.isLong()||value.isInt())&&value.asLong()>1000000000000L)
                {
                    field.put("dataType","TIMESTAMP");
                }
                else {
                    field.put("dataType",detectPrimitiveType(value));
                }
                field.put("Sample Value",truncate(value.asText(),100));

                fields.add(field);

            }
        }

    }

    private String truncate(String text , int maxlength)
    {
        if(text==null)
        {
            return null;
        }
        if(text.length()<=maxlength)
        {
            return text ;
        }
        return text.substring(0,maxlength)+"...";
    }

    private String detectPrimitiveType(JsonNode value)
    {
        if(value.isInt()||value.isLong())
        {
            return "INTEGER" ;
        }
        else if(value.isFloat()||value.isDouble())
        {
            return "FLOAT";
        }
        else {
            return "STRING";
        }
    }

    private boolean isDynamicObject(JsonNode objectNode)
    {
        if(objectNode.size()==0)
        {
            return false;
        }

        Iterator<String> keys = objectNode.fieldNames();
        boolean allValuesAreObjects = true;
        boolean allValuesLookDynamic = true ;

        while(keys.hasNext())
        {
            String key = keys.next();
            JsonNode childValue = objectNode.get(key);

            if(!childValue.isObject())
            {
                allValuesAreObjects = false;
                break;
            }

            if (!key.matches("^[0-9]+$")
                    && !key.matches("^[0-9a-f]{8}-[0-9a-f]{4}-.*")
                    && !key.matches("^[A-Za-z0-9]{10,}$")) {
                allValuesLookDynamic = false;
            }
        }

        return allValuesAreObjects&&allValuesLookDynamic;

    }




}
