(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerTypeResource', ['$resource', function($resource) {
        return $resource('/admin/api/offer-type-list/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/offer-type-list/:number/:size' },
            getList: {
                method:'GET',
                isArray:true,
                url:'/admin/api/offer-type-list/list'
            },
            getOfferFieldRequire:{
                method:'GET',
                url:'/api/offer-type-list/field-require/:id'
            },
            getOfferFieldRequireValue:{
                method:'GET',
                url:'/api/offer-type-list/field-require/value/:id'
            },
            add: {
                method:'POST',
                url:'/admin/api/offer-type-list/register',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("offerType", new Blob([angular.toJson(data.offerType)], {type: "application/json"}));
                    formData.append("fieldRequire", new Blob([angular.toJson(data.fieldRequire)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            existsTagId: {
                method:'GET',
                url:'/admin/api/offer-type-list/existsTagId',
                params: {
                    genreTag: '@genreTag',
                    recommendTag: '@recommnedTag'
                },
                headers: { 'Content-Type': undefined }
            },
            edit: {
                method:'POST',
                url:'/admin/api/offer-type-list/edit/:id',
                id:'@id',
                transformRequest: function (data) {
                    var formData = new FormData();
                    var editData = angular.copy(data.offerType);
                    var arr = [];
                    var type = "application/json";
                    if(data.listAllianceOfferType){
                        formData.append("listAddAllianceOfferType",new Blob([angular.toJson(data.listAllianceOfferType)], {type: type}) );
                    }
                    else {
                        formData.append("listAddAllianceOfferType", new Blob([angular.toJson(arr)], {type: type}) );
                    }
                    if(data.deleteAllianceOfferType){
                        formData.append("listDeleteAllianceOfferType",new Blob([angular.toJson(data.deleteAllianceOfferType)], {type: type}));
                    }else {
                        formData.append("listDeleteAllianceOfferType", new Blob([angular.toJson(arr)], {type: type}) );
                    }
                     formData.append("offerType", new Blob([angular.toJson(editData)], {type: type}));

                    formData.append("fieldRequire", new Blob([angular.toJson(data.fieldRequire)], {type: type}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }

        });
    }]);

    //HBLAB 20210406 Get all alliance domains
    app.factory('allianceDomainsOfferType', ['$resource', function($resource) {
        return $resource('/admin/api/alliance/domains/:offerTypeId', {offerTypeId:'@offerTypeId'});
    }]);
    app.factory('ccOfferType', ['$resource', function($resource) {
        return $resource('/admin/api/ccOfferType/:offerTypeId', {offerTypeId:'@offerTypeId'},{
            add: {
                method:'POST',
                url:'/admin/api/cc-offer-type/register/:offerTypeId',
                offerTypeId:'@offerTypeId',
                headers: { 'Content-Type': undefined }
            },
            delete: {
                method:'DELETE',
                url:'/admin/api/cc-offer-type/delete/:offerTypeId',
                offerTypeId:'@offerTypeId',
                headers: { 'Content-Type': undefined }
            }
        });
    }]);

})();