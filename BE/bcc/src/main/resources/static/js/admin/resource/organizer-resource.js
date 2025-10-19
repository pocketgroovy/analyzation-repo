(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.factory('organizerResource', ['$resource', function($resource) {
		return $resource('/admin/api/organizer/:id', { id:'@id' }, {
			getPage: { method:'GET', url:'/admin/api/organizer/:number/:size' },
			getList: { method:'GET', url:'/admin/api/organizer/list' },
			cleate: {
					method:'POST',
					url:'/admin/api/organizer'
				},
	        edit: {
	                method:'POST', 
	                url:'/admin/api/organizer/edit/:id', 
	                id:'@id',
	                transformRequest: function (data) {
	                    var formData = new FormData();

	                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
	                    var editData = angular.copy(data);

	                    // 画像ファイルの準備
	                    ["castListImg"].forEach(function (imageName) {
	                        if (data[imageName] && data[imageName] != "delete") {
	                            if(Array.isArray(data[imageName])){
	                                // 画像が新規に追加された場合
	                                formData.append("file", data[imageName][0]);
	                            }else{
	                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
	                                formData.append("file", new Blob([angular.toJson(data[imageName])], {type: "application/json"}));
	                            }
	                            // editDataからは画像の情報を削除する
	                            delete editData[imageName];
	                        }else{
	                            // 画像が追加されず、nullの場合
	                            editData[imageName] = "delete";
	                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
	                        }
	                    });

	                    formData.append("organizer", new Blob([angular.toJson(editData)], {type: "application/json"}));
	                    return formData;
	                },
	                headers: { 'Content-Type': undefined }
				},
				editBankAccount: {
					method: 'POST',
					isArray: false,
					url: '/admin/api/organizer/bank:id',
					id: '@id',
					transformRequest: function (data) {
						var formData = new FormData();
	
						var editData = angular.copy(data);
	
						try {
							formData.append("form", new Blob([angular.toJson(editData)], { type: "application/json" }));
						}
						catch (e) {
							window.BlobBuilder = window.BlobBuilder ||
								window.WebKitBlobBuilder ||
								window.MozBlobBuilder ||
								window.MSBlobBuilder;
							if (e.name == 'TypeError' && window.BlobBuilder) {
								var bb = new BlobBuilder();
								bb.append([angular.toJson(editData)]);
	
								var postData = bb.getBlob('application/json');
	
								formData.append("form", postData);
							}
							else if (e.name == "InvalidStateError") {
								formData.append("form", new Blob([angular.toJson(editData)], { type: "application/json" }));
							}
							else {
							}
						}
						return formData;
					},
					headers: { 'Content-Type': undefined }
				},
				getBankAccount: {
					method: 'GET',
					url: '/admin/api/organizer/get_bank',
					isArray: false,
					params: {
						id: '@id'
					}
				},
				getBankAccountV2: {
					method: 'GET',
					url: '/admin/api/organizer/bank-account/:clientId',
					isArray: false
				},
				saveBankAccount: {
					method: 'POST',
					url: '/admin/api/organizer/bank-account/:clientId'
				},
				validateEmail : {
					method : 'GET',
					url: '/admin/api/validateEmail/',
					params: {
						email: '@email'
					}
				}
			});
	}]);
})();