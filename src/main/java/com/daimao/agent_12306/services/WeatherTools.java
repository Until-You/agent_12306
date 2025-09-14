package com.daimao.agent_12306.services;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class WeatherTools {


	/**
	 * 6.Tools
	 * @author wangj
	 * @date 2025/9/14
	 * @desc
	 * @param city
	 * @return java.lang.String
	 */
	@Tool(description="天气查询")
	public String queryWeather(@ToolParam(description="城市名称") String city){
		return city+"暴雪天哦";
	}



}
