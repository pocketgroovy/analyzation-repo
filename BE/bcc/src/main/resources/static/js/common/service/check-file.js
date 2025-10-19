(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.service('fileChecker', function() {

		var extentionImg = ['png', 'jpg', 'jpeg', 'gif', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'pdf', 'txt', 'zip'];
		var extention = ['doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'pdf', 'txt', 'zip'];
		// 指定ファイルがPDFか調べる
		this.isPdf = function(file) {
			// check object
			if (file == null) {
				return false;
			} else if (typeof file === 'object') {
				 if ('type' in file) {
					 return this.checkContentType(file);
				 } else if ('name' in file) {
					 return this.isPdfByName(file.name);
				 } else {
					 return false;
				 }
			} else if (typeof file === 'string') {
				return this.isPdfByName(file);
			} else {
				return false;
			}
        }
        
        // 画像のチェック
        this.isPicture = function(fileName) {
        	
	        	// 有効チェック
	        	if (fileName === null) {
	        		return false;
	        	}
	        	
	        	var type = fileName.split('.');
	        	var prefix = type[type.length - 1].toLowerCase();
	        	if (prefix.match(/jpe?g|png|gif/)) {
	        		return true;
	        	} else {
	        		return false;
	        	}
        }

		this.checkContentType = function (file) {
			var fileToLowerCase = file.type.toLowerCase();
			if (conTentType.includes(fileToLowerCase)) {
				return true;
			}

			return false;
		}

		var conTentType = [
			'application/pdf',
			'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
			'application/msword',
			'application/vnd.ms-excel',
			'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
			'application/vnd.ms-powerpoint',
			'application/vnd.openxmlformats-officedocument.presentationml.presentation',
			'application/zip'
		];
        
        // nullチェック
        this.isNull = function(fileName) {
        		return fileName === null ? true : false;
        }
        
        this.isPdfByName = function(fileName) {
        		var type = fileName.split('.');
			var prefix = type[type.length - 1].toLowerCase();
			return this.checkFile(prefix);
        }

		this.checkFile = function (prefix) {
			if (extention.includes(prefix)
			) {
				return true;
			}

			return false
		}
		//HBLAB 210210525 Validate file
		this.validateFile = function(file) {
			//all valid types
			if(!file){
				return true;
			}
			var fileExtension = file.name.split('.').pop().toLowerCase();
			var fileSize = file.size;

			if (extentionImg.includes(fileExtension) && fileSize <= 10485760) {
				return true;
			}

			return false;
		}

	});
})();