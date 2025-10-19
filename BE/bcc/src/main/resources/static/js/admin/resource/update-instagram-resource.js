(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('updateInstagramResource', ['$resource', function($resource) {
        return $resource('/admin/api/instagram/:id', { id:'@id' }, {
            uploadCsv: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/instagram/upload',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data);
                    
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            },
            uploadZip: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/instagram/zip',
                transformRequest: function (data) {
                    var formData = new FormData();
                    console.log(data.zip);
                    console.log(data.csv);
                    formData.append("zip", data.zip);
                    formData.append("csv", data.csv);
                    
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            },
            validate: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/instagram/validate',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data);
                    
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            },
            registerValidate: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/instagram/register/validate',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data);
                    
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();